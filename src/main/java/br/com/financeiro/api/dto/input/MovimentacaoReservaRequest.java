package br.com.financeiro.api.dto.input;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
public record MovimentacaoReservaRequest(@NotBlank String contaId, @NotNull @DecimalMin(value="0.01") BigDecimal valor, LocalDate data, String observacao) {}
