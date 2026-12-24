package br.com.financeiro.api.dto.output;

import java.math.BigDecimal;

public record EvolucaoMensalItemResponse(
        int ano,
        int mes,
        String competencia,
        String label,
        BigDecimal entradas,
        BigDecimal despesas,
        BigDecimal resultado
) {}
