package br.com.financeiro.api.dto.output;
import java.math.BigDecimal; import java.time.LocalDate;
public record ParcelaDividaResponse(String id, int numeroParcela, BigDecimal valorParcela, LocalDate dataVencimento, String status, BigDecimal valorPago) {}
