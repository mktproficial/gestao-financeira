package br.com.financeiro.api.dto.output;
import java.math.BigDecimal; import java.time.LocalDate;
public record FaturaCartaoResponse(String id, String cartaoId, int competenciaAno, int competenciaMes, LocalDate dataFechamento, LocalDate dataVencimento,
                                    BigDecimal valorTotal, BigDecimal valorPago, BigDecimal saldoAberto, String status) {}
