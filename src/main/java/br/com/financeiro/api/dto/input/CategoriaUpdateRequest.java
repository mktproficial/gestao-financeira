package br.com.financeiro.api.dto.input;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record CategoriaUpdateRequest(
        @NotBlank @Size(max = 100) String nome,
        @Size(max = 20) String cor,
        @DecimalMin(value = "0.00") BigDecimal limiteMensal
) {}
