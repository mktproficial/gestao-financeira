package br.com.financeiro.api.dto.input;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record ReservaUpdateRequest(
        @NotBlank @Size(max = 120) String nome,
        String descricao,
        @DecimalMin(value = "0.00") BigDecimal objetivoValor
) {}
