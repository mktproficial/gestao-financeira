package br.com.financeiro.api.dto.output;
import java.math.BigDecimal; import java.time.LocalDate;
public record ParcelaResponse(String id, String compraId, int numeroParcela, BigDecimal valor, LocalDate dataVencimento, LocalDate dataPagamento, String status, String faturaId) {}
