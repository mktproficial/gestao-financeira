package br.com.financeiro.api.dto.output;

import java.math.BigDecimal;

public record CartaoResponse(
        String id,
        String nome,
        String instituicao,
        String titularNome,
        BigDecimal limiteTotal,
        BigDecimal limiteDisponivel,
        BigDecimal faturaAbertaTotal,
        int diaFechamento,
        int diaVencimento,
        boolean ativo
) {}
