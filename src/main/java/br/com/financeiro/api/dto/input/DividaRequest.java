package br.com.financeiro.api.dto.input;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
public record DividaRequest(
        @NotBlank @Size(max=200) String descricao,
        @Size(max=30) String tipo,
        @NotBlank @Pattern(regexp="PAGAR|RECEBER") String natureza,
        @NotBlank @Size(max=120) String credor,
        @NotBlank @Size(max=120) String devedor,
        String pessoaRelacionadaId,
        @NotNull @DecimalMin(value="0.01") BigDecimal valorOriginal,
        @DecimalMin(value="0.0") BigDecimal taxaJurosMensal,
        @Min(1) Integer quantidadeParcelas,
        LocalDate dataInicio,
        String observacoes
) {}
