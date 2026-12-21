package br.com.financeiro.api.dto.input;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
public record CompraParceladaRequest(
        @NotBlank @Size(max=200) String descricao,
        @NotNull @DecimalMin(value="0.01") BigDecimal valorTotal,
        @Min(1) int quantidadeParcelas,
        @NotNull LocalDate dataCompra,
        LocalDate primeiraCompetencia,
        @NotBlank String pessoaId,
        String contaId,
        String cartaoId,
        String categoriaId,
        String grupoId
) {}
