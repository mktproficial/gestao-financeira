package br.com.financeiro.api.dto.input;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
public record CartaoRequest(@NotBlank @Size(max=120) String nome,
                            @Size(max=120) String instituicao,
                            @NotBlank String titularPessoaId,
                            @NotNull @DecimalMin(value="0.01") BigDecimal limiteTotal,
                            @Min(1) @Max(28) int diaFechamento,
                            @Min(1) @Max(28) int diaVencimento,
                            Boolean ativo) {}
