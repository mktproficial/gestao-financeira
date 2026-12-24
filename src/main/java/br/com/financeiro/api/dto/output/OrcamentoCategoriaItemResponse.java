package br.com.financeiro.api.dto.output;

import java.math.BigDecimal;

public record OrcamentoCategoriaItemResponse(
        String orcamentoId,
        String categoriaId,
        String categoriaNome,
        String categoriaCor,
        BigDecimal valorLimite,
        BigDecimal limiteEspecificoMes,
        BigDecimal limitePadraoCategoria,
        BigDecimal valorGasto,
        BigDecimal valorRestante,
        double percentualConsumido,
        long quantidadeTransacoes,
        String status
) {}
