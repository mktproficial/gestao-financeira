package br.com.financeiro.parcelamento;
import br.com.financeiro.auditoria.AuditoriaService;
import br.com.financeiro.cartao.CartaoCredito;
import br.com.financeiro.cartao.CartaoCreditoRepository;
import br.com.financeiro.cartao.CartaoCreditoService;
import br.com.financeiro.cartao.FaturaCartao;
import br.com.financeiro.categoria.Categoria;
import br.com.financeiro.categoria.CategoriaRepository;
import br.com.financeiro.common.*;
import br.com.financeiro.conta.ContaFinanceira;
import br.com.financeiro.conta.ContaFinanceiraRepository;
import br.com.financeiro.conta.ContaFinanceiraService;
import br.com.financeiro.familia.GrupoFamiliar;
import br.com.financeiro.familia.GrupoFamiliarRepository;
import br.com.financeiro.movimentacao.Movimentacao;
import br.com.financeiro.movimentacao.MovimentacaoRepository;
import br.com.financeiro.pessoa.Pessoa;
import br.com.financeiro.pessoa.PessoaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class ParcelamentoService {
    private final CompraParceladaRepository compraRepo;
    private final ParcelaRepository parcelaRepo;
    private final PessoaRepository pessoaRepo;
    private final ContaFinanceiraRepository contaRepo;
    private final ContaFinanceiraService contaService;
    private final CartaoCreditoRepository cartaoRepo;
    private final CartaoCreditoService cartaoService;
    private final CategoriaRepository categoriaRepo;
    private final GrupoFamiliarRepository grupoRepo;
    private final MovimentacaoRepository movRepo;
    private final AuditoriaService auditoria;

    public ParcelamentoService(CompraParceladaRepository compraRepo, ParcelaRepository parcelaRepo, PessoaRepository pessoaRepo,
                               ContaFinanceiraRepository contaRepo, ContaFinanceiraService contaService, CartaoCreditoRepository cartaoRepo,
                               CartaoCreditoService cartaoService, CategoriaRepository categoriaRepo, GrupoFamiliarRepository grupoRepo,
                               MovimentacaoRepository movRepo, AuditoriaService auditoria) {
        this.compraRepo = compraRepo; this.parcelaRepo = parcelaRepo; this.pessoaRepo = pessoaRepo; this.contaRepo = contaRepo;
        this.contaService = contaService; this.cartaoRepo = cartaoRepo; this.cartaoService = cartaoService;
        this.categoriaRepo = categoriaRepo; this.grupoRepo = grupoRepo; this.movRepo = movRepo; this.auditoria = auditoria;
    }

    @Transactional
    public CompraParcelada criar(String descricao, BigDecimal valorTotal, int quantidadeParcelas, LocalDate dataCompra, LocalDate primeiraCompetencia,
                                 String pessoaId, String contaId, String cartaoId, String categoriaId, String grupoId) {
        if (descricao == null || descricao.isBlank()) throw new BusinessException("DescriÃ§Ã£o Ã© obrigatÃ³ria.");
        if (!Money.positive(valorTotal)) throw new BusinessException("Valor total deve ser maior que zero.");
        if (quantidadeParcelas < 1) throw new BusinessException("Quantidade de parcelas deve ser >= 1.");
        if (dataCompra == null) throw new BusinessException("Data da compra Ã© obrigatÃ³ria.");
        if (primeiraCompetencia == null) primeiraCompetencia = dataCompra;
        Pessoa pessoa = pessoaRepo.findById(pessoaId).orElseThrow(() -> new BusinessException("Pessoa nÃ£o encontrada."));
        ContaFinanceira conta = (contaId != null && !contaId.isBlank()) ? contaRepo.findById(contaId).orElseThrow(() -> new BusinessException("Conta nÃ£o encontrada.")) : null;
        CartaoCredito cartao = (cartaoId != null && !cartaoId.isBlank()) ? cartaoRepo.findById(cartaoId).orElseThrow(() -> new BusinessException("CartÃ£o nÃ£o encontrado.")) : null;
        Categoria categoria = (categoriaId != null && !categoriaId.isBlank()) ? categoriaRepo.findById(categoriaId).orElseThrow(() -> new BusinessException("Categoria nÃ£o encontrada.")) : null;
        GrupoFamiliar grupo = (grupoId != null && !grupoId.isBlank()) ? grupoRepo.findById(grupoId).orElseThrow(() -> new BusinessException("Grupo nÃ£o encontrado.")) : null;
        if (cartao != null && conta != null) throw new BusinessException("Informe conta OU cartÃ£o, nÃ£o ambos.");
        if (cartao == null && conta == null) throw new BusinessException("Informe a conta ou o cartÃ£o da compra.");

        CompraParcelada c = new CompraParcelada();
        c.setDescricao(descricao.trim());
        c.setValorTotal(Money.scale(valorTotal));
        c.setQuantidadeParcelas(quantidadeParcelas);
        c.setDataCompra(dataCompra);
        c.setPrimeiraCompetencia(primeiraCompetencia);
        c.setPessoa(pessoa);
        c.setConta(conta);
        c.setCartaoId(cartao != null ? cartao.getId() : null);
        c.setCategoria(categoria);
        c.setGrupo(grupo);
        compraRepo.save(c);

        List<BigDecimal> valores = dividir(valorTotal, quantidadeParcelas);
        List<Parcela> parcelas = new ArrayList<>();
        for (int i = 0; i < quantidadeParcelas; i++) {
            LocalDate venc = primeiraCompetencia.plusMonths(i);
            Parcela p = new Parcela();
            p.setCompraParcelada(c);
            p.setNumeroParcela(i + 1);
            p.setValor(valores.get(i));
            p.setDataVencimento(venc);
            p.setStatus("PENDENTE");

            if (cartao != null) {
                // Compra no cartÃ£o: gera movimentaÃ§Ã£o de despesa (competÃªncia) UMA VEZ por parcela? 
                // Regra: "Uma compra de R$ 500..." deve ser registrada como despesa uma Ãºnica vez.
                // Para parcelada no cartÃ£o: o compromisso total Ã© a compra; as parcelas sÃ£o cronograma de fatura.
                // Vamos registrar UMA movimentaÃ§Ã£o por parcela? Isso duplicaria o total. NÃƒO.
                // Melhor: registrar UMA movimentaÃ§Ã£o pelo valor total na data da compra (competÃªncia) e vincular parcelas Ã  fatura.
                // Mas tambÃ©m precisamos representar parcelas nas faturas. EntÃ£o: movimentaÃ§Ã£o Ãºnica (valor total) + parcelas vinculadas a faturas.
            }
            parcelas.add(p);
        }
        parcelaRepo.saveAll(parcelas);

        if (cartao != null) {
            // Uma Ãºnica movimentaÃ§Ã£o de despesa (valor total) - competÃªncia = data da compra
            Movimentacao m = new Movimentacao();
            m.setTipo(TipoMovimentacao.DESPESA);
            m.setDescricao(descricao.trim() + " (parcelado " + quantidadeParcelas + "x)");
            m.setValor(Money.scale(valorTotal));
            m.setDataCompetencia(dataCompra);
            m.setDataCaixa(null); // sÃ³ entra no caixa quando fatura paga
            m.setCategoria(categoria);
            m.setPessoa(pessoa);
            m.setConta(null);
            m.setCartaoId(cartao.getId());
            m.setGrupo(grupo);
            m.setStatus(StatusMovimentacao.EFETIVADA);
            m.setCompraParceladaId(c.getId());
            m.setReferenciaTipo("COMPRA_CARTAO_PARCELADA");
            movRepo.save(m);

            // Vincular cada parcela a uma fatura e somar o valor da parcela na fatura
            for (Parcela p : parcelas) {
                FaturaCartao f = cartaoService.obterOuCriarFaturaParaCompra(cartao.getId(), p.getDataVencimento());
                p.setFaturaId(f.getId());
                cartaoService.adicionarValorFatura(f, p.getValor());
            }
            parcelaRepo.saveAll(parcelas);
        } else {
            // Parcelamento sem cartÃ£o (boleto/carnÃª): cria movimentaÃ§Ã£o por parcela? 
            // Aqui cada parcela Ã© um compromisso a pagar no vencimento; registra-se como despesa por competÃªncia de cada parcela.
            // Mas o total nÃ£o deve ser duplicado. Se criarmos uma mov por parcela (cada uma com valor da parcela) a soma = total, sem duplicidade. OK.
            for (Parcela p : parcelas) {
                Movimentacao m = new Movimentacao();
                m.setTipo(TipoMovimentacao.DESPESA);
                m.setDescricao(descricao.trim() + " (" + p.getNumeroParcela() + "/" + quantidadeParcelas + ")");
                m.setValor(p.getValor());
                m.setDataCompetencia(p.getDataVencimento());
                m.setDataPagamentoRecebimento(null);
                m.setDataCaixa(null); // pendente
                m.setCategoria(categoria);
                m.setPessoa(pessoa);
                m.setConta(conta);
                m.setGrupo(grupo);
                m.setStatus(StatusMovimentacao.PENDENTE);
                m.setCompraParceladaId(c.getId());
                m.setParcelaId(p.getId());
                m.setReferenciaTipo("PARCELA_DIRETA");
                movRepo.save(m);
                p.setMovimentacaoId(m.getId());
            }
            parcelaRepo.saveAll(parcelas);
        }

        auditoria.registrar("COMPRA_PARCELADA", c.getId(), "CRIACAO", null, "{\"desc\":\""+esc(descricao)+"\",\"total\":\""+Money.scale(valorTotal)+"\",\"parcelas\":"+quantidadeParcelas+"}", null);
        return c;
    }

    @Transactional
    public void pagarParcela(String parcelaId, LocalDate dataPagamento) {
        Parcela p = parcelaRepo.findById(parcelaId).orElseThrow(() -> new BusinessException("Parcela nÃ£o encontrada."));
        if ("PAGA".equals(p.getStatus()) || "ANTECIPADA".equals(p.getStatus())) throw new BusinessException("Parcela jÃ¡ estÃ¡ paga.");
        if ("CANCELADA".equals(p.getStatus())) throw new BusinessException("Parcela cancelada.");
        CompraParcelada compra = p.getCompraParcelada();
        if (compra.getCartaoId() != null) {
            throw new BusinessException("Parcela de cartÃ£o Ã© quitada pelo pagamento da fatura. Use o menu de cartÃµes/faturas.");
        }
        // parcela direta: efetiva a movimentaÃ§Ã£o e debita conta
        Movimentacao m = movRepo.findById(p.getMovimentacaoId()).orElseThrow(() -> new BusinessException("MovimentaÃ§Ã£o da parcela nÃ£o encontrada."));
        ContaFinanceira conta = m.getConta();
        if (conta != null) {
            contaService.validarSaldoSuficiente(conta, p.getValor());
        }
        LocalDate dt = dataPagamento == null ? LocalDate.now() : dataPagamento;
        m.setStatus(StatusMovimentacao.EFETIVADA);
        m.setDataPagamentoRecebimento(dt);
        m.setDataCaixa(dt);
        movRepo.save(m);
        p.setStatus(dt.isBefore(p.getDataVencimento()) ? "ANTECIPADA" : "PAGA");
        p.setDataPagamento(dt);
        parcelaRepo.save(p);
        auditoria.registrar("PARCELA", p.getId(), "ALTERACAO", null, "{\"status\":\""+p.getStatus()+"\"}", "Pagamento de parcela");
    }

    @Transactional
    public void anteciparParcela(String parcelaId, LocalDate dataPagamento) {
        Parcela p = parcelaRepo.findById(parcelaId).orElseThrow(() -> new BusinessException("Parcela nÃ£o encontrada."));
        if (!"PENDENTE".equals(p.getStatus())) throw new BusinessException("Apenas parcelas pendentes podem ser antecipadas.");
        pagarParcela(parcelaId, dataPagamento == null ? LocalDate.now() : dataPagamento);
        // status jÃ¡ ajustado em pagarParcela (ANTECIPADA se antes do vencimento)
    }

    @Transactional(readOnly=true) public List<CompraParceladaResumo> listar(){ return compraRepo.findAllComPessoa().stream().map(c -> new CompraParceladaResumo(c.getId(),c.getDescricao(),c.getValorTotal(),c.getQuantidadeParcelas(),c.getPessoa().getNome(),c.getDataCompra())).toList(); }
    @Transactional(readOnly=true) public List<CompraParcelada> listarEntidades(){ return compraRepo.findAllComPessoa(); }
    @Transactional(readOnly=true) public List<Parcela> listarParcelas(String compraId){ return parcelaRepo.findByCompraParceladaIdOrderByNumeroParcelaAsc(compraId); }
    @Transactional(readOnly=true) public List<Parcela> listarPendentes(){ return parcelaRepo.findPendentes(); }

    public static List<BigDecimal> dividir(BigDecimal total, int n) {
        BigDecimal totalScaled = Money.scale(total);
        BigDecimal base = totalScaled.divide(BigDecimal.valueOf(n), 2, RoundingMode.DOWN);
        BigDecimal soma = BigDecimal.ZERO;
        List<BigDecimal> out = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            BigDecimal v = (i == n - 1) ? totalScaled.subtract(soma) : base;
            soma = soma.add(v);
            out.add(Money.scale(v));
        }
        return out;
    }

    private String esc(String s){ return s==null?"":s.replace("\\","\\\\").replace("\"","\\\""); }
}

