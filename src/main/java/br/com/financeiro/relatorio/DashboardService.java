package br.com.financeiro.relatorio;
import br.com.financeiro.common.Money;
import br.com.financeiro.common.StatusMovimentacao;
import br.com.financeiro.common.TipoMovimentacao;
import br.com.financeiro.conta.ContaFinanceiraService;
import br.com.financeiro.conta.ContaFinanceiraRepository;
import br.com.financeiro.movimentacao.MovimentacaoRepository;
import br.com.financeiro.reserva.ReservaFinanceiraRepository;
import br.com.financeiro.divida.DividaRepository;
import br.com.financeiro.cartao.FaturaCartaoRepository;
import br.com.financeiro.parcelamento.ParcelaRepository;
import br.com.financeiro.recorrencia.LancamentoRecorrenteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

@Service
public class DashboardService {
    private final MovimentacaoRepository movRepo;
    private final ContaFinanceiraRepository contaRepo;
    private final ContaFinanceiraService contaService;
    private final ReservaFinanceiraRepository reservaRepo;
    private final DividaRepository dividaRepo;
    private final FaturaCartaoRepository faturaRepo;
    private final ParcelaRepository parcelaRepo;
    private final LancamentoRecorrenteRepository lancRepo;

    public DashboardService(MovimentacaoRepository movRepo, ContaFinanceiraRepository contaRepo, ContaFinanceiraService contaService,
                            ReservaFinanceiraRepository reservaRepo, DividaRepository dividaRepo, FaturaCartaoRepository faturaRepo,
                            ParcelaRepository parcelaRepo, LancamentoRecorrenteRepository lancRepo) {
        this.movRepo = movRepo; this.contaRepo = contaRepo; this.contaService = contaService;
        this.reservaRepo = reservaRepo; this.dividaRepo = dividaRepo; this.faturaRepo = faturaRepo;
        this.parcelaRepo = parcelaRepo; this.lancRepo = lancRepo;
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

        // saldos (visão global; para pessoa/grupo filtra)
        contaRepo.findByAtivaTrueOrderByNomeAsc().forEach(c -> {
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

        r.recorrenciasProximas = lancRepo.findByStatusOrderByDataPrevistaAsc("PENDENTE").stream()
                .filter(l -> !l.getDataPrevista().isAfter(hoje.plusDays(15))).count();

        return r;
    }

    private BigDecimal n(BigDecimal v){ return v == null ? BigDecimal.ZERO : v; }
}

