package br.com.financeiro.api.dto.output;

public record PerfilResponse(
        String username,
        String pessoaId,
        String nome,
        String apelido,
        String telefone,
        String observacoes,
        String moeda
) {}
