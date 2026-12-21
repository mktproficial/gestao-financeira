package br.com.financeiro.api.dto.output;
import java.math.BigDecimal; import java.time.LocalDate;
public record PagamentoDividaResponse(String id, String dividaId, String parcelaDividaId, String contaId, LocalDate dataPagamento,
                                      BigDecimal valorPrincipal, BigDecimal valorJuros, BigDecimal valorMulta, BigDecimal valorDesconto,
                                      BigDecimal valorTotal, String observacao) {}
