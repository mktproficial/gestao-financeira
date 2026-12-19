package br.com.financeiro.movimentacao;
import br.com.financeiro.auditoria.AuditoriaService;
import br.com.financeiro.categoria.Categoria;
import br.com.financeiro.categoria.CategoriaRepository;
import br.com.financeiro.common.*;
import br.com.financeiro.conta.ContaFinanceira;
import br.com.financeiro.conta.ContaFinanceiraRepository;
import br.com.financeiro.conta.ContaFinanceiraService;
import br.com.financeiro.familia.GrupoFamiliar;
import br.com.financeiro.familia.GrupoFamiliarRepository;
import br.com.financeiro.pessoa.Pessoa;
import br.com.financeiro.pessoa.PessoaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;

@Service
public class MovimentacaoService {
    private final MovimentacaoRepository repo;
    private final ParticipacaoDespesaRepository partRepo;
    private final AcertoParticipanteRepository acertoRepo;
    private final PessoaRepository pessoaRepo;
    private final ContaFinanceiraRepository contaRepo;
    private final ContaFinanceiraService contaService;
    private final CategoriaRepository categoriaRepo;
    private final GrupoFamiliarRepository grupoRepo;
    private final AuditoriaService auditoria;

    public MovimentacaoService(MovimentacaoRepository repo, ParticipacaoDespesaRepository partRepo, AcertoParticipanteRepository acertoRepo,
                               PessoaRepository pessoaRepo, ContaFinanceiraRepository contaRepo, ContaFinanceiraService contaService,
                               CategoriaRepository categoriaRepo, GrupoFamiliarRepository grupoRepo, AuditoriaService auditoria) {
        this.repo = repo; this.partRepo = partRepo; this.acertoRepo = acertoRepo;
        this.pessoaRepo = pessoaRepo; this.contaRepo = contaRepo; this.contaService = contaService;
        this.categoriaRepo = categoriaRepo; this.grupoRepo = grupoRepo; this.auditoria = auditoria;
    }

    public static class RateioItem {
        public String pessoaId;
        public BigDecimal valor; // usado em modo MANUAL
        public BigDecimal percentual; // usado em modo PERCENTUAL
        public RateioItem() {}
        public RateioItem(String pessoaId, BigDecimal valor) { this.pessoaId = pessoaId; this.valor = valor; }
    }

    @Transactional
    public Movimentacao registrar(TipoMovimentacao tipo, String descricao, BigDecimal valor,
                                  LocalDate dataCompetencia, LocalDate dataPagamento,
                                  String categoriaId, String subcategoriaId,
                                  String pessoaId, String contaId, String grupoId,
                                  String formaPagamento, String observacoes,
                                  StatusMovimentacao status,
                                  List<RateioItem> rateios, String modoRateio) {
        validarBasico(tipo, descricao, valor, dataCompetencia, pessoaId);
        Pessoa pessoa = pessoaRepo.findById(pessoaId).orElseThrow(() -> new BusinessException("Pessoa nÃ£o encontrada."));
        ContaFinanceira conta = null;
        if (contaId != null && !contaId.isBlank()) {
            conta = contaRepo.findById(contaId).orElseThrow(() -> new BusinessException("Conta nÃ£o encontrada."));
            if (!conta.isAtiva()) throw new BusinessException("Conta inativa.");
        }
        Categoria categoria = null;
        if (categoriaId != null && !categoriaId.isBlank()) {
            categoria = categoriaRepo.findById(categoriaId).orElseThrow(() -> new BusinessException("Categoria nÃ£o encontrada."));
            if (tipo == TipoMovimentacao.DESPESA && categoria.getTipo() != TipoCategoria.DESPESA) throw new BusinessException("Categoria informada nÃ£o Ã© de despesa.");
            if (tipo == TipoMovimentacao.ENTRADA && categoria.getTipo() != TipoCategoria.ENTRADA) throw new BusinessException("Categoria informada nÃ£o Ã© de entrada.");
        }
        Categoria sub = null;
        if (subcategoriaId != null && !subcategoriaId.isBlank()) {
            sub = categoriaRepo.findById(subcategoriaId).orElseThrow(() -> new BusinessException("Subcategoria nÃ£o encontrada."));
            if (categoria == null || sub.getParent() == null || !sub.getParent().getId().equals(categoria.getId())) {
                throw new BusinessException("Subcategoria nÃ£o pertence Ã  categoria informada.");
            }
        }
        GrupoFamiliar grupo = null;
        if (grupoId != null && !grupoId.isBlank()) {
            grupo = grupoRepo.findById(grupoId).orElseThrow(() -> new BusinessException("Grupo nÃ£o encontrado."));
        }

        StatusMovimentacao st = status == null ? StatusMovimentacao.EFETIVADA : status;
        // Regra: despesa efetivada com conta afeta saldo (caixa). Validar saldo.
        if (tipo == TipoMovimentacao.DESPESA && st == StatusMovimentacao.EFETIVADA && conta != null) {
            contaService.validarSaldoSuficiente(conta, Money.scale(valor));
        }

        Movimentacao m = new Movimentacao();
        m.setTipo(tipo);
        m.setDescricao(descricao.trim());
        m.setValor(Money.scale(valor));
        m.setDataCompetencia(dataCompetencia);
        m.setDataPagamentoRecebimento(dataPagamento);
        // caixa: se efetivada, usa data pagamento/recebimento ou competencia
        if (st == StatusMovimentacao.EFETIVADA) {
            m.setDataCaixa(dataPagamento != null ? dataPagamento : dataCompetencia);
        }
        m.setCategoria(categoria);
        m.setSubcategoria(sub);
        m.setPessoa(pessoa);
        m.setConta(conta);
        m.setGrupo(grupo);
        m.setFormaPagamento(blankToNull(formaPagamento));
        m.setObservacoes(blankToNull(observacoes));
        m.setStatus(st);
        m.setReferenciaTipo("NORMAL");
        Movimentacao saved = repo.save(m);

        // Rateio (apenas despesas)
        if (tipo == TipoMovimentacao.DESPESA && rateios != null && !rateios.isEmpty()) {
            aplicarRateio(saved, rateios, modoRateio);
        }

        auditoria.registrar("MOVIMENTACAO", saved.getId(), "CRIACAO", null,
                "{\"tipo\":\""+tipo+"\",\"valor\":\""+saved.getValor()+"\",\"desc\":\""+esc(saved.getDescricao())+"\"}", null);
        return saved;
    }

    private void aplicarRateio(Movimentacao m, List<RateioItem> rateios, String modoRateio) {
        String modo = (modoRateio == null ? "MANUAL" : modoRateio.trim().toUpperCase());
        // validar pessoas Ãºnicas
        Set<String> ids = new HashSet<>();
        for (RateioItem r : rateios) {
            if (r.pessoaId == null || r.pessoaId.isBlank()) throw new BusinessException("Participante do rateio sem pessoa.");
            if (!ids.add(r.pessoaId)) throw new BusinessException("Pessoa duplicada no rateio.");
        }
        List<ParticipacaoDespesa> partes = new ArrayList<>();
        BigDecimal total = m.getValor();
        if ("IGUAL".equals(modo)) {
            BigDecimal base = total.divide(BigDecimal.valueOf(rateios.size()), 2, RoundingMode.DOWN);
            BigDecimal soma = BigDecimal.ZERO;
            for (int i = 0; i < rateios.size(); i++) {
                BigDecimal v = (i == rateios.size() - 1) ? total.subtract(soma) : base;
                soma = soma.add(v);
                partes.add(novaParte(m, rateios.get(i).pessoaId, v, null));
            }
        } else if ("PERCENTUAL".equals(modo)) {
            BigDecimal somaPerc = BigDecimal.ZERO;
            BigDecimal somaVal = BigDecimal.ZERO;
            for (int i = 0; i < rateios.size(); i++) {
                RateioItem r = rateios.get(i);
                if (r.percentual == null) throw new BusinessException("Percentual obrigatÃ³rio no rateio percentual.");
                somaPerc = somaPerc.add(r.percentual);
                BigDecimal v = (i == rateios.size() - 1)
                        ? total.subtract(somaVal)
                        : total.multiply(r.percentual).divide(new BigDecimal("100"), 2, RoundingMode.HALF_EVEN);
                somaVal = somaVal.add(v);
                partes.add(novaParte(m, r.pessoaId, v, r.percentual));
            }
            if (somaPerc.compareTo(new BigDecimal("100.00")) != 0 && somaPerc.compareTo(new BigDecimal("100")) != 0) {
                // tolerÃ¢ncia pequena
                if (somaPerc.subtract(new BigDecimal("100")).abs().compareTo(new BigDecimal("0.01")) > 0)
                    throw new BusinessException("Soma dos percentuais deve ser 100%. Atual: " + somaPerc);
            }
        } else { // MANUAL
            BigDecimal soma = BigDecimal.ZERO;
            for (RateioItem r : rateios) {
                if (r.valor == null) throw new BusinessException("Valor obrigatÃ³rio no rateio manual.");
                soma = soma.add(Money.scale(r.valor));
                partes.add(novaParte(m, r.pessoaId, Money.scale(r.valor), null));
            }
            if (soma.compareTo(total) != 0) {
                throw new BusinessException("Soma do rateio (" + Money.fmt(soma) + ") difere do valor total (" + Money.fmt(total) + ").");
            }
        }
        // validar soma final
        BigDecimal somaFinal = partes.stream().map(ParticipacaoDespesa::getValorResponsabilidade).reduce(BigDecimal.ZERO, BigDecimal::add);
        if (somaFinal.compareTo(total) != 0) throw new BusinessException("Rateio invÃ¡lido: soma nÃ£o confere com o total.");
        partRepo.saveAll(partes);
    }

    private ParticipacaoDespesa novaParte(Movimentacao m, String pessoaId, BigDecimal valor, BigDecimal percentual) {
        Pessoa p = pessoaRepo.findById(pessoaId).orElseThrow(() -> new BusinessException("Pessoa do rateio nÃ£o encontrada: " + pessoaId));
        ParticipacaoDespesa pd = new ParticipacaoDespesa();
        pd.setMovimentacao(m);
        pd.setPessoa(p);
        pd.setValorResponsabilidade(Money.scale(valor));
        pd.setPercentual(percentual);
        pd.setValorPago(BigDecimal.ZERO);
        return pd;
    }

    @Transactional
    public Movimentacao cancelar(String id, String justificativa) {
        Movimentacao m = repo.findById(id).orElseThrow(() -> new BusinessException("MovimentaÃ§Ã£o nÃ£o encontrada."));
        if (m.getStatus() == StatusMovimentacao.CANCELADA) throw new BusinessException("MovimentaÃ§Ã£o jÃ¡ estÃ¡ cancelada.");
        if (m.getParcelaId() != null || "PARCELA_CARTAO".equals(m.getReferenciaTipo())) {
            // permitimos cancelar mas com aviso na auditoria; integridade de fatura/parcelas tratada em serviÃ§os especÃ­ficos
        }
        String antes = "{\"status\":\""+m.getStatus()+"\"}";
        m.setStatus(StatusMovimentacao.CANCELADA);
        Movimentacao saved = repo.save(m);
        auditoria.registrar("MOVIMENTACAO", saved.getId(), "CANCELAMENTO", antes, "{\"status\":\"CANCELADA\"}", justificativa);
        return saved;
    }

    @Transactional
    public AcertoParticipante registrarAcerto(String movimentacaoId, String dePessoaId, String paraPessoaId, BigDecimal valor, LocalDate data, String observacao) {
        if (dePessoaId == null || paraPessoaId == null || dePessoaId.equals(paraPessoaId)) throw new BusinessException("Pessoas do acerto invÃ¡lidas.");
        if (!Money.positive(valor)) throw new BusinessException("Valor do acerto deve ser maior que zero.");
        Movimentacao m = movimentacaoId == null || movimentacaoId.isBlank() ? null : repo.findById(movimentacaoId).orElseThrow(() -> new BusinessException("MovimentaÃ§Ã£o nÃ£o encontrada."));
        Pessoa de = pessoaRepo.findById(dePessoaId).orElseThrow(() -> new BusinessException("Pessoa (de) nÃ£o encontrada."));
        Pessoa para = pessoaRepo.findById(paraPessoaId).orElseThrow(() -> new BusinessException("Pessoa (para) nÃ£o encontrada."));
        AcertoParticipante a = new AcertoParticipante();
        a.setMovimentacao(m); a.setDePessoa(de); a.setParaPessoa(para);
        a.setValor(Money.scale(valor)); a.setData(data == null ? LocalDate.now() : data);
        a.setObservacao(blankToNull(observacao));
        AcertoParticipante saved = acertoRepo.save(a);
        // Atualiza valor_pago da participaÃ§Ã£o do devedor, se houver rateio para a movimentaÃ§Ã£o
        if (m != null) {
            List<ParticipacaoDespesa> partes = partRepo.findByMovimentacaoId(m.getId());
            for (ParticipacaoDespesa p : partes) {
                if (p.getPessoa().getId().equals(dePessoaId)) {
                    p.setValorPago(Money.scale(p.getValorPago().add(Money.scale(valor))));
                    partRepo.save(p);
                }
            }
        }
        auditoria.registrar("ACERTO_PARTICIPANTE", saved.getId(), "CRIACAO", null, "{\"valor\":\""+Money.scale(valor)+"\"}", null);
        return saved;
    }


    @Transactional(readOnly=true) public Movimentacao buscar(String id){ return repo.findDetalhadaById(id).orElseThrow(() -> new BusinessException("Movimentacao nao encontrada.")); }
    @Transactional(readOnly=true) public List<MovimentacaoResumo> listarRecentes(){
        return repo.findAllDetalhada().stream().map(this::toResumo).toList();
    }
    @Transactional(readOnly=true) public List<MovimentacaoResumo> listarPorPessoa(String pessoaId){ return repo.findDetalhadaByPessoaId(pessoaId).stream().map(this::toResumo).toList(); }
    @Transactional(readOnly=true) public List<MovimentacaoResumo> listarPorGrupo(String grupoId){ return repo.findDetalhadaByGrupoId(grupoId).stream().map(this::toResumo).toList(); }
    @Transactional(readOnly=true) public List<MovimentacaoResumo> filtrar(String pessoaId, String grupoId, TipoMovimentacao tipo, LocalDate inicio, LocalDate fim){
        return repo.filtrarDetalhado(blankToNull(pessoaId), blankToNull(grupoId), tipo, inicio, fim).stream().map(this::toResumo).toList();
    }
    @Transactional(readOnly=true) public List<ParticipacaoResumo> listarParticipacoes(String movimentacaoId){
        return partRepo.findDetalhadaByMovimentacaoId(movimentacaoId).stream()
                .map(p -> new ParticipacaoResumo(p.getPessoa().getNome(), p.getValorResponsabilidade(), p.getValorPago())).toList();
    }
    @Transactional(readOnly=true) public List<AcertoResumo> listarAcertos(String movimentacaoId){
        return acertoRepo.findDetalhadaByMovimentacaoId(movimentacaoId).stream()
                .map(a -> new AcertoResumo(a.getDePessoa().getNome(), a.getParaPessoa().getNome(), a.getValor(), a.getData(), a.getObservacao())).toList();
    }

    @Transactional(readOnly=true)
    public MovimentacaoResumo buscarResumo(String id){
        return toResumo(buscar(id));
    }

    private MovimentacaoResumo toResumo(Movimentacao m){
        return new MovimentacaoResumo(m.getId(), m.getDataCompetencia(), m.getDataCaixa(), m.getTipo().name(), m.getDescricao(), m.getValor(),
                m.getPessoa()!=null?m.getPessoa().getNome():"-",
                m.getConta()!=null?m.getConta().getNome():"-",
                m.getSubcategoria()!=null?m.getSubcategoria().getNome():(m.getCategoria()!=null?m.getCategoria().getNome():"-"),
                m.getStatus().name());
    }

    private void validarBasico(TipoMovimentacao tipo, String descricao, BigDecimal valor, LocalDate dataCompetencia, String pessoaId) {
        if (tipo == null) throw new BusinessException("Tipo e obrigatorio.");
        if (descricao == null || descricao.isBlank()) throw new BusinessException("Descricao e obrigatoria.");
        if (!Money.positive(valor)) throw new BusinessException("Valor deve ser maior que zero.");
        if (dataCompetencia == null) throw new BusinessException("Data de competencia e obrigatoria.");
        if (pessoaId == null || pessoaId.isBlank()) throw new BusinessException("Pessoa e obrigatoria.");
    }
    private String blankToNull(String s){ return (s==null||s.isBlank())?null:s.trim(); }
    private String esc(String s){ return s==null?"":s.replace("\\","\\\\").replace("\"","\\\""); }
}
