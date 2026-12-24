package br.com.financeiro.api.dto.output;

import java.math.BigDecimal;

public record ReservaResponse(
        String id,
        String nome,
        String descricao,
        String nomeDono,
        BigDecimal saldo,
        BigDecimal objetivoValor,
        double percentualAtingido,
        boolean ativa
) {}
