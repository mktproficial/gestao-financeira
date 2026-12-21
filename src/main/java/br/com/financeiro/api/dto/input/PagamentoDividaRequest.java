package br.com.financeiro.api.dto.input;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
public record PagamentoDividaRequest(
        String parcelaDividaId,
        String contaId,
        LocalDate dataPagamento,
        @DecimalMin(value="0.00") BigDecimal valorPrincipal,
        @DecimalMin(value="0.00") BigDecimal valorJuros,
        @DecimalMin(value="0.00") BigDecimal valorMulta,
        @DecimalMin(value="0.00") BigDecimal valorDesconto,
        String observacao
) {}
