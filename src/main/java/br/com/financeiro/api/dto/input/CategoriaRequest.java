package br.com.financeiro.api.dto.input;

import br.com.financeiro.common.TipoCategoria;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record CategoriaRequest(
        @NotBlank @Size(max = 100) String nome,
        @NotNull TipoCategoria tipo,
        String parentId,
        @Size(max = 20) String cor,
        @DecimalMin(value = "0.00") BigDecimal limiteMensal
) {}
