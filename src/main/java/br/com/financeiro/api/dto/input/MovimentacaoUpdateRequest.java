package br.com.financeiro.api.dto.input;

import br.com.financeiro.common.StatusMovimentacao;
import br.com.financeiro.common.TipoMovimentacao;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public record MovimentacaoUpdateRequest(
        @NotNull TipoMovimentacao tipo,
        @NotBlank @Size(max = 200) String descricao,
        @NotNull @DecimalMin(value = "0.01") BigDecimal valor,
        @NotNull LocalDate dataCompetencia,
        LocalDate dataPagamentoRecebimento,
        String categoriaId,
        String subcategoriaId,
        String contaId,
        @Size(max = 40) String formaPagamento,
        String observacoes,
        StatusMovimentacao status
) {}
