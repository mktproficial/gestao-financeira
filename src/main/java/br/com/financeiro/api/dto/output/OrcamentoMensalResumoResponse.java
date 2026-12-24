package br.com.financeiro.api.dto.output;

import java.math.BigDecimal;
import java.util.List;

public record OrcamentoMensalResumoResponse(
        int ano,
        int mes,
        BigDecimal totalOrcado,
        BigDecimal totalGasto,
        BigDecimal totalGastoComOrcamento,
        BigDecimal totalRestante,
        double percentualGeral,
        List<OrcamentoCategoriaItemResponse> categorias
) {}
