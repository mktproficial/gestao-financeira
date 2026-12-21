package br.com.financeiro.divida;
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
import java.util.List;

@Service
public class DividaService {
    private final DividaRepository repo;
    private final ParcelaDividaRepository parcelaRepo;
    private final PagamentoDividaRepository pagRepo;
    private final PessoaRepository pessoaRepo;
    private final ContaFinanceiraRepository contaRepo;
    private final ContaFinanceiraService contaService;
    private final AuditoriaService auditoria;

    public DividaService(DividaRepository repo, ParcelaDividaRepository parcelaRepo, PagamentoDividaRepository pagRepo,
                         PessoaRepository pessoaRepo, ContaFinanceiraRepository contaRepo, ContaFinanceiraService contaService, AuditoriaService auditoria) {
        this.repo = repo; this.parcelaRepo = parcelaRepo; this.pagRepo = pagRepo;
        this.pessoaRepo = pessoaRepo; this.contaRepo = contaRepo; this.contaService = contaService; this.auditoria = auditoria;
    }

    @Transactional
    public Divida criar(String descricao, String tipo, String natureza, String credor, String devedor, String pessoaRelacionadaId,
                        BigDecimal valorOriginal, BigDecimal taxaJurosMensal, Integer quantidadeParcelas, LocalDate dataInicio, String observacoes) {
        if (descricao == null || descricao.isBlank()) throw new BusinessException("Descrição é obrigatória.");
        if (!"PAGAR".equals(natureza) && !"RECEBER".equals(natureza)) throw new BusinessException("Natureza deve ser PAGAR ou RECEBER.");
        if (!Money.positive(valorOriginal)) throw new BusinessException("Valor original deve ser maior que zero.");
        if (credor == null || credor.isBlank()) throw new BusinessException("Credor é obrigatório.");
        if (devedor == null || devedor.isBlank()) throw new BusinessException("Devedor é obrigatório.");
        Divida d = new Divida();
        d.setDescricao(descricao.trim());
        d.setTipo(tipo == null || tipo.isBlank() ? "OUTRO" : tipo.trim().toUpperCase());
        d.setNatureza(natureza);
        d.setCredor(credor.trim());
        d.setDevedor(devedor.trim());
        if (pessoaRelacionadaId != null && !pessoaRelacionadaId.isBlank()) {
            Pessoa p = pessoaRepo.findById(pessoaRelacionadaId).orElseThrow(() -> new BusinessException("Pessoa relacionada não encontrada."));
            d.setPessoaRelacionada(p);
        }
        d.setValorOriginal(Money.scale(valorOriginal));
        d.setSaldoPendente(Money.scale(valorOriginal));
        d.setTaxaJurosMensal(taxaJurosMensal);
        d.setQuantidadeParcelas(quantidadeParcelas);
        d.setDataInicio(dataInicio == null ? LocalDate.now() : dataInicio);
        d.setStatus("ABERTA");
        d.setObservacoes(observacoes == null || observacoes.isBlank() ? null : observacoes.trim());
        Divida saved = repo.save(d);
        auditoria.registrar("DIVIDA", saved.getId(), "CRIACAO", null, "{\"desc\":\""+esc(saved.getDescricao())+"\",\"valor\":\""+saved.getValorOriginal()+"\"}", null);
        return saved;
    }

    @Transactional
    public PagamentoDivida registrarPagamento(String dividaId, String parcelaDividaId, String contaId, LocalDate dataPagamento,
                                              BigDecimal valorPrincipal, BigDecimal valorJuros, BigDecimal valorMulta, BigDecimal valorDesconto,
                                              String observacao) {
        Divida d = buscar(dividaId);
        if ("QUITADA".equals(d.getStatus()) || "CANCELADA".equals(d.getStatus())) throw new BusinessException("Dívida não está aberta.");
        BigDecimal principal = Money.scale(Money.nvl(valorPrincipal));
        BigDecimal juros = Money.scale(Money.nvl(valorJuros));
        BigDecimal multa = Money.scale(Money.nvl(valorMulta));
        BigDecimal desconto = Money.scale(Money.nvl(valorDesconto));
        BigDecimal total = Money.scale(principal.add(juros).add(multa).subtract(desconto));
        if (!Money.positive(total)) throw new BusinessException("Valor total do pagamento deve ser maior que zero.");
        if (principal.compareTo(d.getSaldoPendente()) > 0) throw new BusinessException("Principal maior que saldo pendente ("+Money.fmt(d.getSaldoPendente())+").");

        ContaFinanceira conta = null;
        if (contaId != null && !contaId.isBlank()) {
            conta = contaRepo.findById(contaId).orElseThrow(() -> new BusinessException("Conta não encontrada."));
            // Para dívida a PAGAR, dinheiro sai da conta (principal+juros+multa-desconto). Para RECEBER, entra.
            if ("PAGAR".equals(d.getNatureza())) {
                contaService.validarSaldoSuficiente(conta, total);
            }
        }

        ParcelaDivida parcela = null;
        if (parcelaDividaId != null && !parcelaDividaId.isBlank()) {
            parcela = parcelaRepo.findById(parcelaDividaId).orElseThrow(() -> new BusinessException("Parcela da dívida não encontrada."));
        }

        PagamentoDivida p = new PagamentoDivida();
        p.setDivida(d); p.setParcelaDivida(parcela); p.setConta(conta);
        p.setDataPagamento(dataPagamento == null ? LocalDate.now() : dataPagamento);
        p.setValorPrincipal(principal); p.setValorJuros(juros); p.setValorMulta(multa); p.setValorDesconto(desconto);
        p.setValorTotal(total);
        p.setObservacao(observacao == null || observacao.isBlank() ? null : observacao.trim());
        pagRepo.save(p);

        d.setSaldoPendente(Money.scale(d.getSaldoPendente().subtract(principal)));
        if (d.getSaldoPendente().compareTo(BigDecimal.ZERO) <= 0) {
            d.setSaldoPendente(BigDecimal.ZERO);
            d.setStatus("QUITADA");
        }
        repo.save(d);

        if (parcela != null) {
            parcela.setValorPago(Money.scale(parcela.getValorPago().add(principal)));
            if (parcela.getValorPago().compareTo(parcela.getValorParcela()) >= 0) parcela.setStatus("PAGA");
            else parcela.setStatus("PARCIAL");
            parcelaRepo.save(parcela);
        }

        auditoria.registrar("PAGAMENTO_DIVIDA", p.getId(), "CRIACAO", null, "{\"divida\":\""+d.getId()+"\",\"total\":\""+total+"\"}", null);
        return p;
    }

    @Transactional
    public void cancelar(String id, String justificativa) {
        Divida d = buscar(id);
        if ("QUITADA".equals(d.getStatus())) throw new BusinessException("Dívida quitada não pode ser cancelada.");
        d.setStatus("CANCELADA");
        repo.save(d);
        auditoria.registrar("DIVIDA", d.getId(), "CANCELAMENTO", null, "{\"status\":\"CANCELADA\"}", justificativa);
    }

    @Transactional(readOnly=true) public Divida buscar(String id){ return repo.findByIdComPessoa(id).orElseThrow(() -> new BusinessException("Dívida não encontrada.")); }
    @Transactional(readOnly=true) public List<Divida> listar(){ return repo.findAllComPessoaOrderByDataInicioDesc(); }
    @Transactional(readOnly=true) public List<PagamentoDivida> listarPagamentos(String dividaId){ return pagRepo.findByDividaIdComDetalhes(dividaId); }
    @Transactional(readOnly=true) public List<ParcelaDivida> listarParcelas(String dividaId){ return parcelaRepo.findByDividaIdOrderByNumeroParcelaAsc(dividaId); }

    private String esc(String s){ return s==null?"":s.replace("\\","\\\\").replace("\"","\\\""); }
}
