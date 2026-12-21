package br.com.financeiro.api.dto.output;

public record PessoaResponse(
        String id,
        String nome,
        String apelido,
        String telefone,
        String observacoes,
        boolean ativo
) {}
