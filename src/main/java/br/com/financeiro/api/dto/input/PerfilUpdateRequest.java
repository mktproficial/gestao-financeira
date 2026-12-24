package br.com.financeiro.api.dto.input;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PerfilUpdateRequest(
        @NotBlank @Size(max = 120) String nome,
        @Size(max = 80) String apelido,
        @Size(max = 40) String telefone,
        String observacoes
) {}
