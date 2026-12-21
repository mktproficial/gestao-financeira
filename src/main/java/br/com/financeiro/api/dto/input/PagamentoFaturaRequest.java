package br.com.financeiro.api.dto.input;
import jakarta.validation.constraints.*; import java.math.BigDecimal; import java.time.LocalDate;
public record PagamentoFaturaRequest(@NotBlank String contaId, @NotNull @DecimalMin(value="0.01") BigDecimal valor, LocalDate data, @Size(max=500) String observacao) {}
