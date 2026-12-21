package br.com.financeiro.api.dto.input;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
public record ContaFinanceiraRequest(
        @NotBlank @Size(max=120) String nome,
        @NotBlank @Size(max=40) String tipo,
        @Size(max=120) String instituicao,
        String pessoaId,
        String grupoId,
        @NotNull @DecimalMin(value="0.00") BigDecimal saldoInicial,
        @NotNull LocalDate dataReferenciaSaldo,
        boolean permiteSaldoNegativo
) {}
