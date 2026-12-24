package br.com.financeiro.relatorio;

import br.com.financeiro.api.controller.MovimentacaoController;
import br.com.financeiro.api.dto.output.*;
import br.com.financeiro.api.mapper.ContaFinanceiraMapper;
import br.com.financeiro.cartao.CartaoCreditoService;
import br.com.financeiro.cartao.FaturaCartaoRepository;
import br.com.financeiro.common.Money;
import br.com.financeiro.common.StatusMovimentacao;
import br.com.financeiro.common.TipoMovimentacao;
import br.com.financeiro.conta.ContaFinanceiraRepository;
import br.com.financeiro.conta.ContaFinanceiraService;
import br.com.financeiro.divida.DividaRepository;
import br.com.financeiro.movimentacao.MovimentacaoRepository;
import br.com.financeiro.movimentacao.MovimentacaoService;
import br.com.financeiro.orcamento.OrcamentoService;
import br.com.financeiro.parcelamento.ParcelaRepository;
import br.com.financeiro.recorrencia.LancamentoRecorrenteRepository;
import br.com.financeiro.reserva.ReservaFinanceiraRepository;
import br.com.financeiro.reserva.ReservaFinanceiraService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class DashboardService {
    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");

    private final MovimentacaoRepository movRepo;
    private final MovimentacaoService movService;
    private final ContaFinanceiraRepository contaRepo;
    private final ContaFinanceiraService contaService;
    private final ContaFinanceiraMapper contaMapper;
    private final ReservaFinanceiraRepository reservaRepo;
    private final ReservaFinanceiraService reservaService;
    private final DividaRepository dividaRepo;
    private final FaturaCartaoRepository faturaRepo;
    private final CartaoCreditoService cartaoService;
    private final ParcelaRepository parcelaRepo;
    private final LancamentoRecorrenteRepository lancRepo;
    private final OrcamentoService orcamentoService;

    public DashboardService(MovimentacaoRepository movRepo, MovimentacaoService movService,
                            ContaFinanceiraRepository contaRepo, ContaFinanceiraService contaService, ContaFinanceiraMapper contaMapper,
                            ReservaFinanceiraRepository reservaRepo, ReservaFinanceiraService reservaService,
                            DividaRepository dividaRepo, FaturaCartaoRepository faturaRepo, CartaoCreditoService cartaoService,
                            ParcelaRepository parcelaRepo, LancamentoRecorrenteRepository lancRepo, OrcamentoService orcamentoService) {
        this.movRepo = movRepo; this.movService = movService;
        this.contaRepo = contaRepo; this.contaService = contaService; this.contaMapper = contaMapper;
        this.reservaRepo = reservaRepo; this.reservaService = reservaService;
        this.dividaRepo = dividaRepo; this.faturaRepo = faturaRepo; this.cartaoService = cartaoService;
        this.parcelaRepo = parcelaRepo; this.lancRepo = lancRepo; this.orcamentoService = orcamentoService;
    }

    public static class Resumo {
        public BigDecimal entradasMes = BigDecimal.ZERO;
        public BigDecimal despesasMes = BigDecimal.ZERO;
        public BigDecimal resultadoMes = BigDecimal.ZERO;
        public BigDecimal saldoContas = BigDecimal.ZERO;
        public BigDecimal totalReservas = BigDecimal.ZERO;
        public BigDecimal dividasPagar = BigDecimal.ZERO;
        public BigDecimal valoresReceber = BigDecimal.ZERO;
        public BigDecimal faturasAbertas = BigDecimal.ZERO;
        public BigDecimal parcelasFuturas = BigDecimal.ZERO;
        public long recorrenciasProximas = 0;
    }

    @Transactional(readOnly = true)
    public Resumo resumoMensal(YearMonth mes, String pessoaId, String grupoId, boolean porCaixa) {
        LocalDate inicio = mes.atDay(1);
        LocalDate fim = mes.atEndOfMonth();
        Resumo r = new Resumo();
        if (pessoaId != null && !pessoaId.isBlank()) {
            if (porCaixa) {
                r.entradasMes = n(movRepo.somaPorPessoaTipoPeriodoCaixa(pessoaId, TipoMovimentacao.ENTRADA, StatusMovimentacao.EFETIVADA, inicio, fim));
                r.despesasMes = n(movRepo.somaPorPessoaTipoPeriodoCaixa(pessoaId, TipoMovimentacao.DESPESA, StatusMovimentacao.EFETIVADA, inicio, fim));
            } else {
                r.entradasMes = n(movRepo.somaPorPessoaTipoPeriodoCompetencia(pessoaId, TipoMovimentacao.ENTRADA, StatusMovimentacao.EFETIVADA, inicio, fim));
                r.despesasMes = n(movRepo.somaPorPessoaTipoPeriodoCompetencia(pessoaId, TipoMovimentacao.DESPESA, StatusMovimentacao.EFETIVADA, inicio, fim));
            }
        } else if (grupoId != null && !grupoId.isBlank()) {
            r.entradasMes = n(movRepo.somaPorGrupoTipoPeriodoCompetencia(grupoId, TipoMovimentacao.ENTRADA, StatusMovimentacao.EFETIVADA, inicio, fim));
            r.despesasMes = n(movRepo.somaPorGrupoTipoPeriodoCompetencia(grupoId, TipoMovimentacao.DESPESA, StatusMovimentacao.EFETIVADA, inicio, fim));
        } else {
            if (porCaixa) {
                r.entradasMes = n(movRepo.somaPorTipoPeriodoCaixa(TipoMovimentacao.ENTRADA, StatusMovimentacao.EFETIVADA, inicio, fim));
                r.despesasMes = n(movRepo.somaPorTipoPeriodoCaixa(TipoMovimentacao.DESPESA, StatusMovimentacao.EFETIVADA, inicio, fim));
            } else {
                r.entradasMes = n(movRepo.somaPorTipoPeriodoCompetencia(TipoMovimentacao.ENTRADA, StatusMovimentacao.EFETIVADA, inicio, fim));
                r.despesasMes = n(movRepo.somaPorTipoPeriodoCompetencia(TipoMovimentacao.DESPESA, StatusMovimentacao.EFETIVADA, inicio, fim));
            }
        }
        r.resultadoMes = Money.scale(r.entradasMes.subtract(r.despesasMes));

        contaRepo.findAtivasComProprietario().forEach(c -> {
            boolean inclui = true;
            if (pessoaId != null && !pessoaId.isBlank()) inclui = c.getPessoa() != null && pessoaId.equals(c.getPessoa().getId());
            if (grupoId != null && !grupoId.isBlank()) inclui = c.getGrupo() != null && grupoId.equals(c.getGrupo().getId());
            if (inclui) r.saldoContas = r.saldoContas.add(contaService.calcularSaldo(c.getId()));
        });
        r.saldoContas = Money.scale(r.saldoContas);

        reservaRepo.findAll().stream().filter(res -> res.isAtiva()).forEach(res -> {
            boolean inclui = true;
            if (pessoaId != null && !pessoaId.isBlank()) inclui = res.getPessoa() != null && pessoaId.equals(res.getPessoa().getId());
            if (grupoId != null && !grupoId.isBlank()) inclui = res.getGrupo() != null && grupoId.equals(res.getGrupo().getId());
            if (inclui) r.totalReservas = r.totalReservas.add(n(res.getSaldo()));
        });
        r.totalReservas = Money.scale(r.totalReservas);

        dividaRepo.findAll().forEach(d -> {
            if (!"ABERTA".equals(d.getStatus()) && !"ATRASADA".equals(d.getStatus())) return;
            boolean inclui = true;
            if (pessoaId != null && !pessoaId.isBlank()) inclui = d.getPessoaRelacionada() != null && pessoaId.equals(d.getPessoaRelacionada().getId());
            if (!inclui) return;
            if ("PAGAR".equals(d.getNatureza())) r.dividasPagar = r.dividasPagar.add(n(d.getSaldoPendente()));
            else r.valoresReceber = r.valoresReceber.add(n(d.getSaldoPendente()));
        });
        r.dividasPagar = Money.scale(r.dividasPagar);
        r.valoresReceber = Money.scale(r.valoresReceber);

        faturaRepo.findAll().forEach(f -> {
            if ("ABERTA".equals(f.getStatus()) || "FECHADA".equals(f.getStatus()) || "PARCIAL".equals(f.getStatus())) {
                boolean inclui = true;
                if (pessoaId != null && !pessoaId.isBlank()) inclui = f.getCartao().getTitular() != null && pessoaId.equals(f.getCartao().getTitular().getId());
                if (inclui) r.faturasAbertas = r.faturasAbertas.add(n(f.getValorTotal()).subtract(n(f.getValorPago())));
            }
        });
        r.faturasAbertas = Money.scale(r.faturasAbertas);

        LocalDate hoje = LocalDate.now();
        parcelaRepo.findPendentes().forEach(p -> {
            boolean inclui = true;
            if (pessoaId != null && !pessoaId.isBlank()) inclui = p.getCompraParcelada().getPessoa() != null && pessoaId.equals(p.getCompraParcelada().getPessoa().getId());
            if (grupoId != null && !grupoId.isBlank()) inclui = p.getCompraParcelada().getGrupo() != null && grupoId.equals(p.getCompraParcelada().getGrupo().getId());
            if (inclui) r.parcelasFuturas = r.parcelasFuturas.add(n(p.getValor()));
        });
        r.parcelasFuturas = Money.scale(r.parcelasFuturas);

        r.recorrenciasProximas = lancRepo.findPendentesComConta().stream()
                .filter(l -> !l.getDataPrevista().isAfter(hoje.plusDays(15))).count();

        return r;
    }

    @Transactional(readOnly = true)
    public DashboardResumoResponse dashboardCompleto(YearMonth mes, boolean porCaixa) {
        Resumo r = resumoMensal(mes, null, null, porCaixa);
        double taxaPoupanca = r.entradasMes.compareTo(BigDecimal.ZERO) > 0
                ? r.resultadoMes.multiply(BigDecimal.valueOf(100))
                .divide(r.entradasMes, 1, RoundingMode.HALF_UP)
                .doubleValue()
                : 0.0;
        BigDecimal patrimonioLiquido = Money.scale(
                r.saldoContas.add(r.totalReservas).add(r.valoresReceber)
                        .subtract(r.faturasAbertas).subtract(r.dividasPagar)
        );

        List<ContaFinanceiraResponse> contas = contaService.listarAtivasResumos().stream()
                .map(contaMapper::toResponse).toList();

        List<CartaoResponse> cartoes = cartaoService.listar().stream()
                .filter(c -> c.ativo)
                .map(c -> {
                    BigDecimal disp = cartaoService.calcularLimiteDisponivel(c.id);
                    BigDecimal aberto = Money.scale(Money.nvl(c.limiteTotal).subtract(Money.nvl(disp)).max(BigDecimal.ZERO));
                    return new CartaoResponse(c.id, c.nome, c.instituicao, c.titularNome,
                            Money.scale(c.limiteTotal), disp, aberto, c.diaFechamento, c.diaVencimento, c.ativo);
                }).toList();

        List<ReservaResponse> reservas = reservaService.listar().stream()
                .filter(res -> res.ativa)
                .map(res -> new ReservaResponse(res.id, res.nome, res.descricao, res.nomeDono,
                        res.saldo, res.objetivoValor, res.percentualAtingido, res.ativa))
                .toList();

        List<OrcamentoCategoriaItemResponse> gastosPorCategoria = orcamentoService
                .resumoMensal(mes.getYear(), mes.getMonthValue())
                .categorias().stream()
                .filter(c -> c.valorGasto().compareTo(BigDecimal.ZERO) > 0 || c.valorLimite() != null)
                .toList();

        List<MovimentacaoResponse> recentes = movService.listarRecentes().stream()
                .limit(8)
                .map(MovimentacaoController::toResp)
                .toList();

        return new DashboardResumoResponse(
                mes.getYear(), mes.getMonthValue(),
                r.entradasMes, r.despesasMes, r.resultadoMes, taxaPoupanca,
                r.saldoContas, r.totalReservas, patrimonioLiquido,
                r.dividasPagar, r.valoresReceber, r.faturasAbertas, r.parcelasFuturas, r.recorrenciasProximas,
                contas, cartoes, reservas, gastosPorCategoria, recentes
        );
    }

    @Transactional(readOnly = true)
    public List<EvolucaoMensalItemResponse> evolucaoMensal(int meses, YearMonth ateMes, boolean porCaixa) {
        int qtd = Math.max(1, Math.min(24, meses));
        YearMonth fimMes = ateMes != null ? ateMes : YearMonth.now();
        List<EvolucaoMensalItemResponse> serie = new ArrayList<>();

        for (int i = qtd - 1; i >= 0; i--) {
            YearMonth ym = fimMes.minusMonths(i);
            LocalDate inicio = ym.atDay(1);
            LocalDate fim = ym.atEndOfMonth();
            BigDecimal entradas = porCaixa
                    ? n(movRepo.somaPorTipoPeriodoCaixa(TipoMovimentacao.ENTRADA, StatusMovimentacao.EFETIVADA, inicio, fim))
                    : n(movRepo.somaPorTipoPeriodoCompetencia(TipoMovimentacao.ENTRADA, StatusMovimentacao.EFETIVADA, inicio, fim));
            BigDecimal despesas = porCaixa
                    ? n(movRepo.somaPorTipoPeriodoCaixa(TipoMovimentacao.DESPESA, StatusMovimentacao.EFETIVADA, inicio, fim))
                    : n(movRepo.somaPorTipoPeriodoCompetencia(TipoMovimentacao.DESPESA, StatusMovimentacao.EFETIVADA, inicio, fim));
            BigDecimal resultado = Money.scale(entradas.subtract(despesas));
            String mesCurto = ym.getMonth().getDisplayName(TextStyle.SHORT, PT_BR).replace(".", "");
            String label = mesCurto.substring(0, 1).toUpperCase(PT_BR) + mesCurto.substring(1) + "/" + String.format("%02d", ym.getYear() % 100);
            serie.add(new EvolucaoMensalItemResponse(
                    ym.getYear(), ym.getMonthValue(),
                    String.format("%04d-%02d", ym.getYear(), ym.getMonthValue()),
                    label,
                    Money.scale(entradas), Money.scale(despesas), resultado
            ));
        }
        return serie;
    }

    private BigDecimal n(BigDecimal v) { return v == null ? BigDecimal.ZERO : v; }
}
