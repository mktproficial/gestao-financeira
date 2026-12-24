package br.com.financeiro.reserva;

import br.com.financeiro.auditoria.AuditoriaService;
import br.com.financeiro.common.BusinessException;
import br.com.financeiro.common.Money;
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
import java.util.List;

@Service
public class ReservaFinanceiraService {
    private final ReservaFinanceiraRepository repo;
    private final MovimentacaoReservaRepository movRepo;
    private final PessoaRepository pessoaRepo;
    private final GrupoFamiliarRepository grupoRepo;
    private final ContaFinanceiraRepository contaRepo;
    private final ContaFinanceiraService contaService;
    private final AuditoriaService auditoria;

    public ReservaFinanceiraService(ReservaFinanceiraRepository repo, MovimentacaoReservaRepository movRepo, PessoaRepository pessoaRepo,
                                    GrupoFamiliarRepository grupoRepo, ContaFinanceiraRepository contaRepo, ContaFinanceiraService contaService, AuditoriaService auditoria) {
        this.repo = repo; this.movRepo = movRepo; this.pessoaRepo = pessoaRepo; this.grupoRepo = grupoRepo;
        this.contaRepo = contaRepo; this.contaService = contaService; this.auditoria = auditoria;
    }

    @Transactional
    public ReservaFinanceira criar(String nome, String descricao, String pessoaId, String grupoId, BigDecimal objetivo, BigDecimal saldoInicial) {
        if (nome == null || nome.isBlank()) throw new BusinessException("Nome da reserva é obrigatório.");
        boolean temPessoa = pessoaId != null && !pessoaId.isBlank();
        boolean temGrupo = grupoId != null && !grupoId.isBlank();
        if (temPessoa == temGrupo) throw new BusinessException("Reserva deve ter exatamente um proprietário: pessoa OU grupo.");
        ReservaFinanceira r = new ReservaFinanceira();
        r.setNome(nome.trim());
        r.setDescricao(blank(descricao));
        if (temPessoa) {
            Pessoa p = pessoaRepo.findById(pessoaId).orElseThrow(() -> new BusinessException("Pessoa não encontrada."));
            r.setPessoa(p);
        } else {
            GrupoFamiliar g = grupoRepo.findById(grupoId).orElseThrow(() -> new BusinessException("Grupo não encontrado."));
            r.setGrupo(g);
        }
        r.setObjetivoValor(objetivo == null ? null : Money.scale(objetivo));
        r.setSaldo(Money.scale(Money.nvl(saldoInicial)));
        r.setAtiva(true);
        ReservaFinanceira saved = repo.save(r);
        auditoria.registrar("RESERVA", saved.getId(), "CRIACAO", null, "{\"nome\":\"" + esc(saved.getNome()) + "\"}", null);
        return saved;
    }

    @Transactional
    public ReservaFinanceira atualizar(String id, String nome, String descricao, BigDecimal objetivo) {
        ReservaFinanceira r = buscar(id);
        if (nome == null || nome.isBlank()) throw new BusinessException("Nome da reserva é obrigatório.");
        if (objetivo != null && objetivo.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("Objetivo da reserva não pode ser negativo.");
        }
        String antes = "{\"nome\":\"" + esc(r.getNome()) + "\"}";
        r.setNome(nome.trim());
        r.setDescricao(blank(descricao));
        r.setObjetivoValor(objetivo == null ? null : Money.scale(objetivo));
        ReservaFinanceira saved = repo.save(r);
        auditoria.registrar("RESERVA", saved.getId(), "ALTERACAO", antes, "{\"nome\":\"" + esc(saved.getNome()) + "\"}", null);
        return saved;
    }

    @Transactional
    public void desativar(String id) {
        ReservaFinanceira r = buscar(id);
        r.setAtiva(false);
        repo.save(r);
        auditoria.registrar("RESERVA", r.getId(), "DESATIVACAO", null, null, null);
    }

    @Transactional
    public MovimentacaoReserva depositar(String reservaId, String contaId, BigDecimal valor, LocalDate data, String observacao) {
        ReservaFinanceira r = buscar(reservaId);
        if (!r.isAtiva()) throw new BusinessException("Reserva inativa.");
        ContaFinanceira c = contaRepo.findById(contaId).orElseThrow(() -> new BusinessException("Conta não encontrada."));
        if (!Money.positive(valor)) throw new BusinessException("Valor do depósito deve ser maior que zero.");
        contaService.validarSaldoSuficiente(c, Money.scale(valor));
        MovimentacaoReserva m = new MovimentacaoReserva();
        m.setReserva(r); m.setConta(c); m.setTipo("DEPOSITO"); m.setValor(Money.scale(valor));
        m.setData(data == null ? LocalDate.now() : data); m.setObservacao(blank(observacao));
        movRepo.save(m);
        r.setSaldo(Money.scale(r.getSaldo().add(Money.scale(valor))));
        repo.save(r);
        auditoria.registrar("MOVIMENTACAO_RESERVA", m.getId(), "CRIACAO", null, "{\"tipo\":\"DEPOSITO\",\"valor\":\"" + Money.scale(valor) + "\"}", null);
        return m;
    }

    @Transactional
    public MovimentacaoReserva retirar(String reservaId, String contaId, BigDecimal valor, LocalDate data, String observacao) {
        ReservaFinanceira r = buscar(reservaId);
        if (!r.isAtiva()) throw new BusinessException("Reserva inativa.");
        ContaFinanceira c = contaRepo.findById(contaId).orElseThrow(() -> new BusinessException("Conta não encontrada."));
        if (!Money.positive(valor)) throw new BusinessException("Valor da retirada deve ser maior que zero.");
        if (r.getSaldo().compareTo(Money.scale(valor)) < 0) throw new BusinessException("Saldo insuficiente na reserva.");
        MovimentacaoReserva m = new MovimentacaoReserva();
        m.setReserva(r); m.setConta(c); m.setTipo("RETIRADA"); m.setValor(Money.scale(valor));
        m.setData(data == null ? LocalDate.now() : data); m.setObservacao(blank(observacao));
        movRepo.save(m);
        r.setSaldo(Money.scale(r.getSaldo().subtract(Money.scale(valor))));
        repo.save(r);
        auditoria.registrar("MOVIMENTACAO_RESERVA", m.getId(), "CRIACAO", null, "{\"tipo\":\"RETIRADA\",\"valor\":\"" + Money.scale(valor) + "\"}", null);
        return m;
    }

    @Transactional(readOnly = true)
    public ReservaFinanceira buscar(String id) {
        return repo.findById(id).orElseThrow(() -> new BusinessException("Reserva não encontrada."));
    }

    @Transactional(readOnly = true)
    public List<ReservaResumo> listar() {
        return repo.findAllComProprietario().stream().map(this::toResumo).toList();
    }

    @Transactional(readOnly = true)
    public List<MovimentacaoReservaResumo> historico(String reservaId) {
        return movRepo.findDetalhadaByReservaId(reservaId).stream()
                .map(m -> new MovimentacaoReservaResumo(m.getData(), m.getTipo(), m.getValor(), m.getConta().getNome(), m.getObservacao())).toList();
    }

    public ReservaResumo toResumo(ReservaFinanceira r) {
        double perc = 0.0;
        if (r.getObjetivoValor() != null && r.getObjetivoValor().compareTo(BigDecimal.ZERO) > 0) {
            perc = Money.nvl(r.getSaldo()).multiply(BigDecimal.valueOf(100))
                    .divide(r.getObjetivoValor(), 1, RoundingMode.HALF_UP)
                    .doubleValue();
        }
        return new ReservaResumo(r.getId(), r.getNome(), r.getDescricao(), r.getNomeDono(),
                Money.scale(Money.nvl(r.getSaldo())), r.getObjetivoValor(), perc, r.isAtiva());
    }

    private String blank(String s) { return (s == null || s.isBlank()) ? null : s.trim(); }
    private String esc(String s) { return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\""); }
}
