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
        ContaFinanceira c = buscarEntidade(id);
        if (nome == null || nome.isBlank()) throw new BusinessException("Nome da conta e obrigatorio.");
        if (tipo == null || tipo.isBlank()) throw new BusinessException("Tipo da conta e obrigatorio.");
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
        ContaFinanceira c = buscarEntidade(id);
        c.setAtiva(false);
        repo.save(c);
        auditoria.registrar("CONTA", c.getId(), "DESATIVACAO", null, null, null);
    }

    @Transactional
    public void reativar(String id) {
        ContaFinanceira c = buscarEntidade(id);
        c.setAtiva(true);
        repo.save(c);
        auditoria.registrar("CONTA", c.getId(), "REATIVACAO", null, null, null);
    }

    @Transactional(readOnly = true)
    public ContaFinanceira buscar(String id) {
        return repo.findByIdComProprietario(id).orElseThrow(() -> new BusinessException("Conta nao encontrada."));
    }

    @Transactional(readOnly = true)
    public ContaFinanceira buscarEntidade(String id) {
        return repo.findById(id).orElseThrow(() -> new BusinessException("Conta nao encontrada."));
    }

    @Transactional(readOnly = true)
    public ContaResumo buscarResumo(String id) {
        ContaFinanceira c = buscar(id);
        return toResumo(c);
    }

    @Transactional(readOnly = true)
    public List<ContaFinanceira> listar() { return repo.findAllComProprietario(); }

    @Transactional(readOnly = true)
    public List<ContaFinanceira> listarAtivas() { return repo.findAtivasComProprietario(); }

    @Transactional(readOnly = true)
    public List<ContaResumo> listarResumos() {
        return repo.findAllComProprietario().stream().map(this::toResumo).toList();
    }

    @Transactional(readOnly = true)
    public List<ContaResumo> listarAtivasResumos() {
        return repo.findAtivasComProprietario().stream().map(this::toResumo).toList();
    }

    @Transactional(readOnly = true)
    public List<ContaFinanceira> listarPorPessoa(String pessoaId) { return repo.findByPessoaIdComProprietario(pessoaId); }

    @Transactional(readOnly = true)
    public BigDecimal calcularSaldo(String contaId) {
        ContaFinanceira c = buscarEntidade(contaId);
        BigDecimal saldo = Money.nvl(c.getSaldoInicial());
        BigDecimal entradas = Money.nvl(movRepo.somaPorContaETipo(contaId, TipoMovimentacao.ENTRADA, StatusMovimentacao.EFETIVADA));
        BigDecimal saidas = Money.nvl(movRepo.somaPorContaETipo(contaId, TipoMovimentacao.DESPESA, StatusMovimentacao.EFETIVADA));
        saldo = saldo.add(entradas).subtract(saidas);
        BigDecimal transfIn = Money.nvl(transfRepo.somaEntradas(contaId));
        BigDecimal transfOut = Money.nvl(transfRepo.somaSaidas(contaId));
        saldo = saldo.add(transfIn).subtract(transfOut);
        BigDecimal depReserva = Money.nvl(reservaMovRepo.somaDepositosPorConta(contaId));
        BigDecimal retReserva = Money.nvl(reservaMovRepo.somaRetiradasPorConta(contaId));
        saldo = saldo.subtract(depReserva).add(retReserva);
        BigDecimal pgFaturas = Money.nvl(movRepo.somaPagamentosFaturaPorConta(contaId));
        saldo = saldo.subtract(pgFaturas);
        BigDecimal pgDivida = Money.nvl(movRepo.somaPagamentosDividaPorConta(contaId));
        saldo = saldo.subtract(pgDivida);
        return Money.scale(saldo);
    }

    @Transactional(readOnly = true)
    public void validarSaldoSuficiente(ContaFinanceira conta, BigDecimal valorSaida) {
        BigDecimal saldo = calcularSaldo(conta.getId());
        if (saldo.subtract(valorSaida).compareTo(BigDecimal.ZERO) < 0 && !conta.isPermiteSaldoNegativo()) {
            throw new BusinessException("Saldo insuficiente na conta '" + conta.getNome() + "'. Saldo atual: " + Money.fmt(saldo) + ", valor: " + Money.fmt(valorSaida));
        }
    }

    private ContaResumo toResumo(ContaFinanceira c) {
        String proprietario;
        String tipoProprietario;
        if (c.getPessoa() != null) {
            proprietario = c.getPessoa().getNome();
            tipoProprietario = "PESSOA";
        } else if (c.getGrupo() != null) {
            proprietario = c.getGrupo().getNome();
            tipoProprietario = "GRUPO";
        } else {
            proprietario = "-";
            tipoProprietario = "-";
        }
        return new ContaResumo(c.getId(), c.getNome(), c.getTipo(), c.getInstituicao(), proprietario, tipoProprietario,
                c.getSaldoInicial(), calcularSaldo(c.getId()), c.getDataReferenciaSaldo(), c.isAtiva(), c.isPermiteSaldoNegativo());
    }

    private void validar(String nome, String tipo, String pessoaId, String grupoId, BigDecimal saldoInicial, LocalDate dataRef) {
        if (nome == null || nome.isBlank()) throw new BusinessException("Nome da conta e obrigatorio.");
        if (tipo == null || tipo.isBlank()) throw new BusinessException("Tipo da conta e obrigatorio.");
        boolean temPessoa = pessoaId != null && !pessoaId.isBlank();
        boolean temGrupo = grupoId != null && !grupoId.isBlank();
        if (temPessoa == temGrupo) throw new BusinessException("Conta deve ter exatamente um proprietario: pessoa OU grupo.");
        if (saldoInicial == null) throw new BusinessException("Saldo inicial e obrigatorio.");
        if (dataRef == null) throw new BusinessException("Data de referencia do saldo e obrigatoria.");
    }

    private void aplicar(ContaFinanceira c, String nome, String tipo, String instituicao, String pessoaId, String grupoId,
                         BigDecimal saldoInicial, LocalDate dataRef, boolean permiteNegativo) {
        c.setNome(nome.trim());
        c.setTipo(tipo.trim().toUpperCase());
        c.setInstituicao(instituicao == null || instituicao.isBlank() ? null : instituicao.trim());
        if (pessoaId != null && !pessoaId.isBlank()) {
            Pessoa p = pessoaRepo.findById(pessoaId).orElseThrow(() -> new BusinessException("Pessoa nao encontrada."));
            c.setPessoa(p); c.setGrupo(null);
        } else {
            GrupoFamiliar g = grupoRepo.findById(grupoId).orElseThrow(() -> new BusinessException("Grupo nao encontrado."));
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