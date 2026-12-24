package br.com.financeiro.api.dto.input;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record OrcamentoRequest(
        @NotBlank String categoriaId,
        @Min(2000) @Max(2100) int ano,
        @Min(1) @Max(12) int mes,
        @NotNull @DecimalMin(value = "0.01") BigDecimal valorLimite,
        Boolean aplicarComoPadrao
) {}
