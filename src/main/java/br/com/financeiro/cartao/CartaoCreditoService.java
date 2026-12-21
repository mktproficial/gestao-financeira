package br.com.financeiro.cartao;
import br.com.financeiro.auditoria.AuditoriaService;
import br.com.financeiro.common.BusinessException;
import br.com.financeiro.common.Money;
import br.com.financeiro.conta.ContaFinanceira;
import br.com.financeiro.conta.ContaFinanceiraRepository;
import br.com.financeiro.conta.ContaFinanceiraService;
import br.com.financeiro.pessoa.Pessoa;
import br.com.financeiro.pessoa.PessoaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
public class CartaoCreditoService {
    private final CartaoCreditoRepository cartaoRepo;
    private final FaturaCartaoRepository faturaRepo;
    private final PagamentoFaturaRepository pagRepo;
    private final PessoaRepository pessoaRepo;
    private final ContaFinanceiraRepository contaRepo;
    private final ContaFinanceiraService contaService;
    private final AuditoriaService auditoria;

    public CartaoCreditoService(CartaoCreditoRepository cartaoRepo, FaturaCartaoRepository faturaRepo, PagamentoFaturaRepository pagRepo,
                                PessoaRepository pessoaRepo, ContaFinanceiraRepository contaRepo, ContaFinanceiraService contaService, AuditoriaService auditoria) {
        this.cartaoRepo = cartaoRepo; this.faturaRepo = faturaRepo; this.pagRepo = pagRepo;
        this.pessoaRepo = pessoaRepo; this.contaRepo = contaRepo; this.contaService = contaService; this.auditoria = auditoria;
    }

    @Transactional
    public CartaoCredito cadastrar(String nome, String instituicao, String titularId, BigDecimal limite, int diaFechamento, int diaVencimento) {
        if (nome == null || nome.isBlank()) throw new BusinessException("Nome do cartão é obrigatório.");
        Pessoa titular = pessoaRepo.findById(titularId).orElseThrow(() -> new BusinessException("Titular não encontrado."));
        if (!Money.positive(limite)) throw new BusinessException("Limite deve ser maior que zero.");
        if (diaFechamento < 1 || diaFechamento > 28) throw new BusinessException("Dia de fechamento deve ser entre 1 e 28.");
        if (diaVencimento < 1 || diaVencimento > 28) throw new BusinessException("Dia de vencimento deve ser entre 1 e 28.");
        CartaoCredito c = new CartaoCredito();
        c.setNome(nome.trim()); c.setInstituicao(instituicao==null||instituicao.isBlank()?null:instituicao.trim());
        c.setTitular(titular); c.setLimiteTotal(Money.scale(limite));
        c.setDiaFechamento(diaFechamento); c.setDiaVencimento(diaVencimento); c.setAtivo(true);
        CartaoCredito saved = cartaoRepo.save(c);
        auditoria.registrar("CARTAO", saved.getId(), "CRIACAO", null, "{\"nome\":\""+esc(saved.getNome())+"\"}", null);
        return saved;
    }

    @Transactional
    public CartaoCredito atualizar(String id, String nome, String instituicao, BigDecimal limite, int diaFechamento, int diaVencimento, boolean ativo) {
        CartaoCredito c = buscar(id);
        if (nome == null || nome.isBlank()) throw new BusinessException("Nome do cartão é obrigatório.");
        c.setNome(nome.trim()); c.setInstituicao(instituicao==null||instituicao.isBlank()?null:instituicao.trim());
        c.setLimiteTotal(Money.scale(limite)); c.setDiaFechamento(diaFechamento); c.setDiaVencimento(diaVencimento); c.setAtivo(ativo);
        return cartaoRepo.save(c);
    }

    @Transactional(readOnly=true) public CartaoCredito buscar(String id){ return cartaoRepo.findByIdComTitular(id).orElseThrow(() -> new BusinessException("Cartão não encontrado.")); }
    @Transactional(readOnly=true) public List<CartaoResumo> listar(){ return cartaoRepo.findAllComTitular().stream().map(c -> new CartaoResumo(c.getId(),c.getNome(),c.getInstituicao(),c.getTitular().getNome(),c.getLimiteTotal(),c.getDiaFechamento(),c.getDiaVencimento(),c.isAtivo())).toList(); }
    @Transactional(readOnly=true) public List<CartaoCredito> listarEntidades(){ return cartaoRepo.findAllComTitular(); }
    @Transactional(readOnly=true) public List<FaturaCartao> listarFaturas(String cartaoId){ buscar(cartaoId); return faturaRepo.findByCartaoIdOrderByCompetenciaAnoDescCompetenciaMesDesc(cartaoId); }
    @Transactional(readOnly=true) public List<FaturaCartao> listarFaturasAbertas(String cartaoId){ buscar(cartaoId); return faturaRepo.findAbertas(cartaoId); }
    @Transactional(readOnly=true) public List<PagamentoFatura> listarPagamentos(String faturaId){ return pagRepo.findByFaturaIdComDetalhes(faturaId); }

    /**
     * Determina a fatura (competência) para uma compra na data informada, criando a fatura se necessário.
     * Regra: compra após o fechamento cai na fatura do mês seguinte.
     */
    @Transactional
    public FaturaCartao obterOuCriarFaturaParaCompra(String cartaoId, LocalDate dataCompra) {
        CartaoCredito cartao = cartaoRepo.findById(cartaoId).orElseThrow(() -> new BusinessException("Cartão não encontrado."));
        YearMonth competencia = YearMonth.from(dataCompra);
        if (dataCompra.getDayOfMonth() > cartao.getDiaFechamento()) {
            competencia = competencia.plusMonths(1);
        }
        return obterOuCriarFatura(cartao, competencia);
    }

    @Transactional
    public FaturaCartao obterOuCriarFatura(CartaoCredito cartao, YearMonth competencia) {
        return faturaRepo.findByCartaoIdAndCompetenciaAnoAndCompetenciaMes(cartao.getId(), competencia.getYear(), competencia.getMonthValue())
                .orElseGet(() -> {
                    FaturaCartao f = new FaturaCartao();
                    f.setCartao(cartao);
                    f.setCompetenciaAno(competencia.getYear());
                    f.setCompetenciaMes(competencia.getMonthValue());
                    LocalDate fechamento = safeDate(competencia.getYear(), competencia.getMonthValue(), cartao.getDiaFechamento());
                    // vencimento pode ser no mesmo mês ou no mês seguinte dependendo do cartão; simplificação: se vencimento <= fechamento, vence no mês seguinte
                    YearMonth mesVenc = (cartao.getDiaVencimento() <= cartao.getDiaFechamento()) ? competencia.plusMonths(1) : competencia;
                    LocalDate vencimento = safeDate(mesVenc.getYear(), mesVenc.getMonthValue(), cartao.getDiaVencimento());
                    f.setDataFechamento(fechamento);
                    f.setDataVencimento(vencimento);
                    f.setValorTotal(BigDecimal.ZERO);
                    f.setValorPago(BigDecimal.ZERO);
                    f.setStatus("ABERTA");
                    return faturaRepo.save(f);
                });
    }

    @Transactional
    public void adicionarValorFatura(FaturaCartao fatura, BigDecimal valor) {
        fatura.setValorTotal(Money.scale(fatura.getValorTotal().add(Money.scale(valor))));
        atualizarStatusFatura(fatura);
        faturaRepo.save(fatura);
    }

    @Transactional
    public PagamentoFatura pagarFatura(String faturaId, String contaId, BigDecimal valor, LocalDate data, String observacao) {
        FaturaCartao f = faturaRepo.findById(faturaId).orElseThrow(() -> new BusinessException("Fatura não encontrada."));
        ContaFinanceira conta = contaRepo.findById(contaId).orElseThrow(() -> new BusinessException("Conta não encontrada."));
        if (!Money.positive(valor)) throw new BusinessException("Valor do pagamento deve ser maior que zero.");
        BigDecimal saldoAberto = Money.scale(f.getValorTotal().subtract(f.getValorPago()));
        if (Money.scale(valor).compareTo(saldoAberto) > 0) throw new BusinessException("Pagamento maior que o saldo aberto da fatura ("+Money.fmt(saldoAberto)+").");
        contaService.validarSaldoSuficiente(conta, Money.scale(valor));
        PagamentoFatura p = new PagamentoFatura();
        p.setFatura(f); p.setConta(conta); p.setDataPagamento(data == null ? LocalDate.now() : data);
        p.setValor(Money.scale(valor)); p.setObservacao(observacao==null||observacao.isBlank()?null:observacao.trim());
        pagRepo.save(p);
        f.setValorPago(Money.scale(f.getValorPago().add(Money.scale(valor))));
        atualizarStatusFatura(f);
        faturaRepo.save(f);
        auditoria.registrar("PAGAMENTO_FATURA", p.getId(), "CRIACAO", null, "{\"fatura\":\""+f.getId()+"\",\"valor\":\""+Money.scale(valor)+"\"}", null);
        return p;
    }

    @Transactional
    public void fecharFaturasVencidas() {
        LocalDate hoje = LocalDate.now();
        for (FaturaCartao f : faturaRepo.findAll()) {
            if (("ABERTA".equals(f.getStatus()) || "PARCIAL".equals(f.getStatus())) && !hoje.isBefore(f.getDataFechamento())) {
                if (f.getValorPago().compareTo(BigDecimal.ZERO) == 0) f.setStatus("FECHADA");
                else if (f.getValorPago().compareTo(f.getValorTotal()) < 0) f.setStatus("PARCIAL");
                else f.setStatus("PAGA");
                faturaRepo.save(f);
            }
        }
    }

    @Transactional(readOnly=true)
    public BigDecimal calcularLimiteDisponivel(String cartaoId) {
        CartaoCredito c = buscar(cartaoId);
        BigDecimal aberto = BigDecimal.ZERO;
        for (FaturaCartao f : faturaRepo.findAbertas(cartaoId)) {
            aberto = aberto.add(f.getValorTotal().subtract(f.getValorPago()));
        }
        return Money.scale(c.getLimiteTotal().subtract(aberto));
    }

    private void atualizarStatusFatura(FaturaCartao f) {
        if (f.getValorPago().compareTo(BigDecimal.ZERO) == 0) {
            f.setStatus(LocalDate.now().isAfter(f.getDataFechamento()) ? "FECHADA" : "ABERTA");
        } else if (f.getValorPago().compareTo(f.getValorTotal()) >= 0) {
            f.setStatus("PAGA");
        } else {
            f.setStatus("PARCIAL");
        }
    }

    private LocalDate safeDate(int year, int month, int day) {
        YearMonth ym = YearMonth.of(year, month);
        return LocalDate.of(year, month, Math.min(day, ym.lengthOfMonth()));
    }
    private String esc(String s){ return s==null?"":s.replace("\\","\\\\").replace("\"","\\\""); }
}
