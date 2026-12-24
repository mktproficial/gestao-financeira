package br.com.financeiro.api.dto.output;

import java.math.BigDecimal;
import java.util.List;

public record DashboardResumoResponse(
        int ano,
        int mes,
        BigDecimal entradasMes,
        BigDecimal despesasMes,
        BigDecimal resultadoMes,
        double taxaPoupanca,
        BigDecimal saldoContas,
        BigDecimal totalReservas,
        BigDecimal patrimonioLiquido,
        BigDecimal dividasPagar,
        BigDecimal valoresReceber,
        BigDecimal faturasAbertas,
        BigDecimal parcelasFuturas,
        long recorrenciasProximas,
        List<ContaFinanceiraResponse> contas,
        List<CartaoResponse> cartoes,
        List<ReservaResponse> reservas,
        List<OrcamentoCategoriaItemResponse> gastosPorCategoria,
        List<MovimentacaoResponse> transacoesRecentes
) {}
