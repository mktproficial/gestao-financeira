package br.com.financeiro.api.dto.output;
import java.math.BigDecimal; import java.time.LocalDate;
public record PagamentoFaturaResponse(String id, String faturaId, String contaId, LocalDate dataPagamento, BigDecimal valor, String observacao) {}
