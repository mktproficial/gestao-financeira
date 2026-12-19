package br.com.financeiro.conta;
import br.com.financeiro.auditoria.AuditoriaService;
import br.com.financeiro.common.BusinessException;
import br.com.financeiro.common.Money;
import br.com.financeiro.common.StatusMovimentacao;
import br.com.financeiro.common.TipoMovimentacao;
import br.com.financeiro.familia.GrupoFamiliar;
import br.com.financeiro.familia.GrupoFamiliarRepository;
import br.com.financeiro.movimentacao.MovimentacaoRepository;
import br.com.financeiro.pessoa.Pessoa;
import br.com.financeiro.pessoa.PessoaRepository;
import br.com.financeiro.reserva.MovimentacaoReservaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class ContaFinanceiraService {
    private final ContaFinanceiraRepository repo;
    private final PessoaRepository pessoaRepo;
    private final GrupoFamiliarRepository grupoRepo;
    private final MovimentacaoRepository movRepo;
    private final TransferenciaRepository transfRepo;
    private final MovimentacaoReservaRepository reservaMovRepo;
    private final AuditoriaService auditoria;

    public ContaFinanceiraService(ContaFinanceiraRepository repo, PessoaRepository pessoaRepo, GrupoFamiliarRepository grupoRepo,
                                  MovimentacaoRepository movRepo, TransferenciaRepository transfRepo,
                                  MovimentacaoReservaRepository reservaMovRepo, AuditoriaService auditoria) {
        this.repo = repo; this.pessoaRepo = pessoaRepo; this.grupoRepo = grupoRepo;
        this.movRepo = movRepo; this.transfRepo = transfRepo; this.reservaMovRepo = reservaMovRepo; this.auditoria = auditoria;
    }

    @Transactional
    public ContaFinanceira criar(String nome, String tipo, String instituicao, String pessoaId, String grupoId,
                                 BigDecimal saldoInicial, LocalDate dataRef, boolean permiteNegativo) {
        validar(nome, tipo, pessoaId, grupoId, saldoInicial, dataRef);
        ContaFinanceira c = new ContaFinanceira();
        aplicar(c, nome, tipo, instituicao, pessoaId, grupoId, saldoInicial, dataRef, permiteNegativo);
        c.setAtiva(true);
        ContaFinanceira saved = repo.save(c);
        auditoria.registrar("CONTA", saved.getId(), "CRIACAO", null, resumo(saved), null);
        return saved;
    }

    @Transactional
    public ContaFinanceira atualizar(String id, String nome, String tipo, String instituicao, boolean permiteNegativo) {
        ContaFinanceira c = buscar(id);
        if (nome == null || nome.isBlank()) throw new BusinessException("Nome da conta é obrigatório.");
        if (tipo == null || tipo.isBlank()) throw new BusinessException("Tipo da conta é obrigatório.");
        String antes = resumo(c);
        c.setNome(nome.trim());
        c.setTipo(tipo.trim().toUpperCase());
        c.setInstituicao(instituicao == null || instituicao.isBlank() ? null : instituicao.trim());
        c.setPermiteSaldoNegativo(permiteNegativo);
        ContaFinanceira saved = repo.save(c);
        auditoria.registrar("CONTA", saved.getId(), "ALTERACAO", antes, resumo(saved), null);
        return saved;
    }

    @Transactional
    public void desativar(String id) {
        ContaFinanceira c = buscar(id);
        c.setAtiva(false);
        repo.save(c);
        auditoria.registrar("CONTA", c.getId(), "DESATIVACAO", null, null, null);
    }

    @Transactional(readOnly = true)
    public ContaFinanceira buscar(String id) {
        return repo.findById(id).orElseThrow(() -> new BusinessException("Conta não encontrada."));
    }

    @Transactional(readOnly = true)
    public List<ContaFinanceira> listar() { return repo.findAllByOrderByNomeAsc(); }
    @Transactional(readOnly = true)
    public List<ContaFinanceira> listarAtivas() { return repo.findByAtivaTrueOrderByNomeAsc(); }
    @Transactional(readOnly = true)
    public List<ContaFinanceira> listarPorPessoa(String pessoaId) { return repo.findByPessoaIdOrderByNomeAsc(pessoaId); }

    @Transactional(readOnly = true)
    public BigDecimal calcularSaldo(String contaId) {
        ContaFinanceira c = buscar(contaId);
        BigDecimal saldo = Money.nvl(c.getSaldoInicial());
        // Movimentações efetivadas (caixa) que impactam a conta
        BigDecimal entradas = Money.nvl(movRepo.somaPorContaETipo(contaId, TipoMovimentacao.ENTRADA, StatusMovimentacao.EFETIVADA));
        BigDecimal saidas = Money.nvl(movRepo.somaPorContaETipo(contaId, TipoMovimentacao.DESPESA, StatusMovimentacao.EFETIVADA));
        saldo = saldo.add(entradas).subtract(saidas);
        // Transferências
        BigDecimal transfIn = Money.nvl(transfRepo.somaEntradas(contaId));
        BigDecimal transfOut = Money.nvl(transfRepo.somaSaidas(contaId));
        saldo = saldo.add(transfIn).subtract(transfOut);
        // Movimentações de reserva (depósito sai da conta, retirada entra na conta)
        BigDecimal depReserva = Money.nvl(reservaMovRepo.somaDepositosPorConta(contaId));
        BigDecimal retReserva = Money.nvl(reservaMovRepo.somaRetiradasPorConta(contaId));
        saldo = saldo.subtract(depReserva).add(retReserva);
        // Pagamentos de fatura de cartão saem da conta (registrados em pagamentos_fatura)
        BigDecimal pgFaturas = Money.nvl(movRepo.somaPagamentosFaturaPorConta(contaId));
        saldo = saldo.subtract(pgFaturas);
        // Pagamentos de dívida saem/entram? depende da natureza; tratados via movimentação ou pagamento_divida.
        // Pagamentos de dívida vinculados a conta (saída de dinheiro real)
        BigDecimal pgDivida = Money.nvl(movRepo.somaPagamentosDividaPorConta(contaId));
        saldo = saldo.subtract(pgDivida);
        return Money.scale(saldo);
    }

    public void validarSaldoSuficiente(ContaFinanceira conta, BigDecimal valorSaida) {
        BigDecimal saldo = calcularSaldo(conta.getId());
        if (saldo.subtract(valorSaida).compareTo(BigDecimal.ZERO) < 0 && !conta.isPermiteSaldoNegativo()) {
            throw new BusinessException("Saldo insuficiente na conta '" + conta.getNome() + "'. Saldo atual: " + Money.fmt(saldo) + ", valor: " + Money.fmt(valorSaida));
        }
    }

    private void validar(String nome, String tipo, String pessoaId, String grupoId, BigDecimal saldoInicial, LocalDate dataRef) {
        if (nome == null || nome.isBlank()) throw new BusinessException("Nome da conta é obrigatório.");
        if (tipo == null || tipo.isBlank()) throw new BusinessException("Tipo da conta é obrigatório.");
        boolean temPessoa = pessoaId != null && !pessoaId.isBlank();
        boolean temGrupo = grupoId != null && !grupoId.isBlank();
        if (temPessoa == temGrupo) throw new BusinessException("Conta deve ter exatamente um proprietário: pessoa OU grupo.");
        if (saldoInicial == null) throw new BusinessException("Saldo inicial é obrigatório.");
        if (dataRef == null) throw new BusinessException("Data de referência do saldo é obrigatória.");
    }

    private void aplicar(ContaFinanceira c, String nome, String tipo, String instituicao, String pessoaId, String grupoId,
                         BigDecimal saldoInicial, LocalDate dataRef, boolean permiteNegativo) {
        c.setNome(nome.trim());
        c.setTipo(tipo.trim().toUpperCase());
        c.setInstituicao(instituicao == null || instituicao.isBlank() ? null : instituicao.trim());
        if (pessoaId != null && !pessoaId.isBlank()) {
            Pessoa p = pessoaRepo.findById(pessoaId).orElseThrow(() -> new BusinessException("Pessoa não encontrada."));
            c.setPessoa(p); c.setGrupo(null);
        } else {
            GrupoFamiliar g = grupoRepo.findById(grupoId).orElseThrow(() -> new BusinessException("Grupo não encontrado."));
            c.setGrupo(g); c.setPessoa(null);
        }
        c.setSaldoInicial(Money.scale(saldoInicial));
        c.setDataReferenciaSaldo(dataRef);
        c.setPermiteSaldoNegativo(permiteNegativo);
    }

    private String resumo(ContaFinanceira c) {
        return "{\"id\":\""+c.getId()+"\",\"nome\":\""+esc(c.getNome())+"\",\"tipo\":\""+esc(c.getTipo())+"\"}";
    }
    private String esc(String s){ return s==null?"":s.replace("\\","\\\\").replace("\"","\\\""); }
}
