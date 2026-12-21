package br.com.financeiro.api.dto.input;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
public record TransferenciaRequest(
        @NotBlank String contaOrigemId,
        @NotBlank String contaDestinoId,
        @NotNull @DecimalMin(value="0.01") BigDecimal valor,
        @NotNull LocalDate data,
        @Size(max=500) String observacao
) {}
