package br.com.financeiro.recorrencia;
import br.com.financeiro.auditoria.AuditoriaService;
import br.com.financeiro.categoria.Categoria;
import br.com.financeiro.categoria.CategoriaRepository;
import br.com.financeiro.common.*;
import br.com.financeiro.conta.ContaFinanceira;
import br.com.financeiro.conta.ContaFinanceiraRepository;
import br.com.financeiro.familia.GrupoFamiliar;
import br.com.financeiro.familia.GrupoFamiliarRepository;
import br.com.financeiro.movimentacao.Movimentacao;
import br.com.financeiro.movimentacao.MovimentacaoRepository;
import br.com.financeiro.movimentacao.MovimentacaoService;
import br.com.financeiro.pessoa.Pessoa;
import br.com.financeiro.pessoa.PessoaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class RecorrenciaService {
    private final ContaRecorrenteRepository contaRepo;
    private final LancamentoRecorrenteRepository lancRepo;
    private final PessoaRepository pessoaRepo;
    private final ContaFinanceiraRepository contaFinRepo;
    private final CategoriaRepository categoriaRepo;
    private final GrupoFamiliarRepository grupoRepo;
    private final MovimentacaoService movimentacaoService;
    private final MovimentacaoRepository movRepo;
    private final AuditoriaService auditoria;

    public RecorrenciaService(ContaRecorrenteRepository contaRepo, LancamentoRecorrenteRepository lancRepo, PessoaRepository pessoaRepo,
                              ContaFinanceiraRepository contaFinRepo, CategoriaRepository categoriaRepo, GrupoFamiliarRepository grupoRepo,
                              MovimentacaoService movimentacaoService, MovimentacaoRepository movRepo, AuditoriaService auditoria) {
        this.contaRepo = contaRepo; this.lancRepo = lancRepo; this.pessoaRepo = pessoaRepo; this.contaFinRepo = contaFinRepo;
        this.categoriaRepo = categoriaRepo; this.grupoRepo = grupoRepo; this.movimentacaoService = movimentacaoService; this.movRepo = movRepo; this.auditoria = auditoria;
    }

    @Transactional
    public ContaRecorrente criar(String nome, String tipo, BigDecimal valor, String categoriaId, String pessoaId, String contaId, String grupoId,
                                 String periodicidade, Integer intervaloDias, Integer diaVencimento, LocalDate inicio, LocalDate fim) {
        if (nome == null || nome.isBlank()) throw new BusinessException("Nome Ã© obrigatÃ³rio.");
        if (!"ENTRADA".equals(tipo) && !"DESPESA".equals(tipo)) throw new BusinessException("Tipo deve ser ENTRADA ou DESPESA.");
        if (!Money.positive(valor)) throw new BusinessException("Valor previsto deve ser maior que zero.");
        Pessoa pessoa = pessoaRepo.findById(pessoaId).orElseThrow(() -> new BusinessException("Pessoa nÃ£o encontrada."));
        ContaRecorrente c = new ContaRecorrente();
        c.setNome(nome.trim()); c.setTipo(tipo); c.setValorPrevisto(Money.scale(valor));
        c.setPessoa(pessoa);
        if (categoriaId != null && !categoriaId.isBlank()) c.setCategoria(categoriaRepo.findById(categoriaId).orElseThrow(() -> new BusinessException("Categoria nÃ£o encontrada.")));
        if (contaId != null && !contaId.isBlank()) c.setConta(contaFinRepo.findById(contaId).orElseThrow(() -> new BusinessException("Conta nÃ£o encontrada.")));
        if (grupoId != null && !grupoId.isBlank()) c.setGrupo(grupoRepo.findById(grupoId).orElseThrow(() -> new BusinessException("Grupo nÃ£o encontrado.")));
        c.setPeriodicidade(periodicidade == null ? "MENSAL" : periodicidade.trim().toUpperCase());
        c.setIntervaloDias(intervaloDias);
        c.setDiaVencimento(diaVencimento);
        c.setDataInicio(inicio == null ? LocalDate.now() : inicio);
        c.setDataFim(fim);
        c.setAtiva(true);
        validarPeriodicidade(c);
        ContaRecorrente saved = contaRepo.save(c);
        auditoria.registrar("CONTA_RECORRENTE", saved.getId(), "CRIACAO", null, "{\"nome\":\""+esc(saved.getNome())+"\"}", null);
        return saved;
    }

    @Transactional
    public int gerarLancamentosPendentes(LocalDate ate) {
        LocalDate limite = ate == null ? LocalDate.now().plusMonths(1) : ate;
        int gerados = 0;
        for (ContaRecorrente c : contaRepo.findByAtivaTrueOrderByNomeAsc()) {
            LocalDate cursor = proximaData(c, c.getDataInicio());
            if (cursor == null) continue;
            // start from first relevant date
            cursor = c.getDataInicio();
            // iterate occurrences
            int guard = 0;
            LocalDate d = primeiraOcorrencia(c);
            while (d != null && !d.isAfter(limite) && guard++ < 500) {
                if (c.getDataFim() != null && d.isAfter(c.getDataFim())) break;
                if (!d.isBefore(c.getDataInicio())) {
                    String comp = competencia(c, d);
                    boolean exists = lancRepo.findByContaRecorrenteIdAndCompetencia(c.getId(), comp).isPresent();
                    if (!exists) {
                        LancamentoRecorrente l = new LancamentoRecorrente();
                        l.setContaRecorrente(c);
                        l.setCompetencia(comp);
                        l.setDataPrevista(d);
                        l.setValorPrevisto(c.getValorPrevisto());
                        l.setStatus("PENDENTE");
                        lancRepo.save(l);
                        gerados++;
                    }
                }
                d = proximaData(c, d);
            }
        }
        return gerados;
    }

    @Transactional
    public Movimentacao confirmarPagamento(String lancamentoId, LocalDate dataPagamento) {
        LancamentoRecorrente l = lancRepo.findById(lancamentoId).orElseThrow(() -> new BusinessException("LanÃ§amento recorrente nÃ£o encontrado."));
        if ("PAGO".equals(l.getStatus())) throw new BusinessException("LanÃ§amento jÃ¡ foi pago.");
        if ("CANCELADO".equals(l.getStatus())) throw new BusinessException("LanÃ§amento cancelado.");
        ContaRecorrente c = l.getContaRecorrente();
        TipoMovimentacao tipo = "ENTRADA".equals(c.getTipo()) ? TipoMovimentacao.ENTRADA : TipoMovimentacao.DESPESA;
        Movimentacao m = movimentacaoService.registrar(tipo, c.getNome() + " (" + l.getCompetencia() + ")", l.getValorPrevisto(),
                l.getDataPrevista(), dataPagamento == null ? l.getDataPrevista() : dataPagamento,
                c.getCategoria() != null ? c.getCategoria().getId() : null, null,
                c.getPessoa().getId(), c.getConta() != null ? c.getConta().getId() : null,
                c.getGrupo() != null ? c.getGrupo().getId() : null,
                null, "Gerado por recorrÃªncia " + c.getNome(), StatusMovimentacao.EFETIVADA, null, null);
        l.setStatus("PAGO");
        l.setMovimentacaoId(m.getId());
        lancRepo.save(l);
        // link back
        m.setRecorrenciaLancamentoId(l.getId());
        movRepo.save(m);
        auditoria.registrar("LANCAMENTO_RECORRENTE", l.getId(), "ALTERACAO", null, "{\"status\":\"PAGO\"}", "Pagamento confirmado");
        return m;
    }

    @Transactional public void pausar(String id){ ContaRecorrente c = buscar(id); c.setAtiva(false); contaRepo.save(c); auditoria.registrar("CONTA_RECORRENTE", id, "ALTERACAO", null, "{\"ativa\":false}", "Pausada"); }
    @Transactional public void reativar(String id){ ContaRecorrente c = buscar(id); c.setAtiva(true); contaRepo.save(c); auditoria.registrar("CONTA_RECORRENTE", id, "ALTERACAO", null, "{\"ativa\":true}", "Reativada"); }
    @Transactional public void encerrar(String id, LocalDate fim){ ContaRecorrente c = buscar(id); c.setAtiva(false); c.setDataFim(fim == null ? LocalDate.now() : fim); contaRepo.save(c); auditoria.registrar("CONTA_RECORRENTE", id, "ALTERACAO", null, "{\"encerrada\":true}", "Encerrada"); }
    @Transactional public void excluirLogico(String id){ ContaRecorrente c = buscar(id); c.setAtiva(false); c.setDataFim(LocalDate.now()); contaRepo.save(c); auditoria.registrar("CONTA_RECORRENTE", id, "EXCLUSAO_LOGICA", null, null, "ExclusÃ£o lÃ³gica"); }

    @Transactional(readOnly=true) public ContaRecorrente buscar(String id){ return contaRepo.findById(id).orElseThrow(() -> new BusinessException("Conta recorrente nÃ£o encontrada.")); }
    @Transactional(readOnly=true) public List<ContaRecorrente> listar(){ return contaRepo.findAllByOrderByNomeAsc(); }
    @Transactional(readOnly=true) public List<LancamentoRecorrente> listarLancamentos(String contaRecorrenteId){ return lancRepo.findByContaRecorrenteIdOrderByDataPrevistaDesc(contaRecorrenteId); }
    @Transactional(readOnly=true) public List<LancamentoRecorrenteResumo> listarPendentes(){ return lancRepo.findPendentesComConta().stream().map(l -> new LancamentoRecorrenteResumo(l.getId(), l.getContaRecorrente().getNome(), l.getCompetencia(), l.getDataPrevista(), l.getValorPrevisto(), l.getStatus())).toList(); }

    private void validarPeriodicidade(ContaRecorrente c) {
        String p = c.getPeriodicidade();
        if ("PERSONALIZADA".equals(p) && (c.getIntervaloDias() == null || c.getIntervaloDias() < 1)) {
            throw new BusinessException("Periodicidade personalizada exige intervalo de dias >= 1.");
        }
        if (("MENSAL".equals(p)||"BIMESTRAL".equals(p)||"TRIMESTRAL".equals(p)||"SEMESTRAL".equals(p)||"ANUAL".equals(p)) && c.getDiaVencimento() != null) {
            if (c.getDiaVencimento() < 1 || c.getDiaVencimento() > 28) throw new BusinessException("Dia de vencimento deve ser entre 1 e 28.");
        }
    }

    private LocalDate primeiraOcorrencia(ContaRecorrente c) {
        LocalDate base = c.getDataInicio();
        if (c.getDiaVencimento() != null && isMensalOuMaior(c.getPeriodicidade())) {
            int dia = Math.min(c.getDiaVencimento(), YearMonth.from(base).lengthOfMonth());
            LocalDate d = LocalDate.of(base.getYear(), base.getMonthValue(), dia);
            if (d.isBefore(base)) d = plusPeriodo(d, c);
            return d;
        }
        return base;
    }

    private LocalDate proximaData(ContaRecorrente c, LocalDate atual) {
        return plusPeriodo(atual, c);
    }

    private LocalDate plusPeriodo(LocalDate d, ContaRecorrente c) {
        return switch (c.getPeriodicidade()) {
            case "DIARIA" -> d.plusDays(1);
            case "SEMANAL" -> d.plusWeeks(1);
            case "QUINZENAL" -> d.plusDays(15);
            case "MENSAL" -> d.plusMonths(1);
            case "BIMESTRAL" -> d.plusMonths(2);
            case "TRIMESTRAL" -> d.plusMonths(3);
            case "SEMESTRAL" -> d.plusMonths(6);
            case "ANUAL" -> d.plusYears(1);
            case "PERSONALIZADA" -> d.plusDays(c.getIntervaloDias() == null ? 30 : c.getIntervaloDias());
            default -> d.plusMonths(1);
        };
    }

    private boolean isMensalOuMaior(String p) {
        return List.of("MENSAL","BIMESTRAL","TRIMESTRAL","SEMESTRAL","ANUAL").contains(p);
    }

    private String competencia(ContaRecorrente c, LocalDate d) {
        if (isMensalOuMaior(c.getPeriodicidade()) || "PERSONALIZADA".equals(c.getPeriodicidade()) || "QUINZENAL".equals(c.getPeriodicidade())) {
            return YearMonth.from(d).toString(); // YYYY-MM
        }
        // semanal/diaria: usa data ISO como competÃªncia para garantir unicidade por ocorrÃªncia
        if ("SEMANAL".equals(c.getPeriodicidade())) {
            // YYYY-Www
            java.time.temporal.WeekFields wf = java.time.temporal.WeekFields.ISO;
            int week = d.get(wf.weekOfWeekBasedYear());
            int year = d.get(wf.weekBasedYear());
            return String.format("%04d-W%02d", year, week);
        }
        return d.toString(); // diaria
    }
    private String esc(String s){ return s==null?"":s.replace("\\","\\\\").replace("\"","\\\""); }
}

