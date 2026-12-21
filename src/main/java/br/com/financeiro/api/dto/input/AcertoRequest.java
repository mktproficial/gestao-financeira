package br.com.financeiro.api.dto.input;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
public record AcertoRequest(
        String movimentacaoId,
        @NotBlank String dePessoaId,
        @NotBlank String paraPessoaId,
        @NotNull @DecimalMin(value="0.01") BigDecimal valor,
        LocalDate data,
        String observacao
) {}
