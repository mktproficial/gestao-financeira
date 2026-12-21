package br.com.financeiro.api.dto.input;
import jakarta.validation.constraints.*;
public record ContaFinanceiraUpdateRequest(
        @NotBlank @Size(max=120) String nome,
        @NotBlank @Size(max=40) String tipo,
        @Size(max=120) String instituicao,
        boolean permiteSaldoNegativo
) {}
