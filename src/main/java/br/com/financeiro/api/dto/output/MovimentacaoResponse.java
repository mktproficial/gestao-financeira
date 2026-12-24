package br.com.financeiro.api.dto.output;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MovimentacaoResponse(
        String id,
        LocalDate dataCompetencia,
        LocalDate dataCaixa,
        LocalDate dataPagamentoRecebimento,
        String tipo,
        String descricao,
        BigDecimal valor,
        String pessoaId,
        String pessoaNome,
        String contaId,
        String contaNome,
        String categoriaId,
        String subcategoriaId,
        String categoriaNome,
        String categoriaCor,
        String formaPagamento,
        String observacoes,
        String status
) {}
