package br.com.financeiro.api.dto.input;
import br.com.financeiro.common.StatusMovimentacao;
import br.com.financeiro.common.TipoMovimentacao;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
public record MovimentacaoRequest(
        @NotNull TipoMovimentacao tipo,
        @NotBlank @Size(max=200) String descricao,
        @NotNull @DecimalMin(value="0.01") BigDecimal valor,
        @NotNull LocalDate dataCompetencia,
        LocalDate dataPagamentoRecebimento,
        String categoriaId,
        String subcategoriaId,
        @NotBlank String pessoaId,
        String contaId,
        String grupoId,
        @Size(max=40) String formaPagamento,
        String observacoes,
        StatusMovimentacao status,
        List<RateioItemRequest> rateios,
        String modoRateio
) {
    public record RateioItemRequest(@NotBlank String pessoaId, BigDecimal valor, BigDecimal percentual) {}
}
