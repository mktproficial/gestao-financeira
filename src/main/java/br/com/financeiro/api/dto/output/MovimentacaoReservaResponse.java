package br.com.financeiro.api.dto.output;
import java.math.BigDecimal; import java.time.LocalDate;
public record MovimentacaoReservaResponse(LocalDate data, String tipo, BigDecimal valor, String contaNome, String observacao) {}
