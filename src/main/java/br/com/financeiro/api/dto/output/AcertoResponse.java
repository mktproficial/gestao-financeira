package br.com.financeiro.api.dto.output;
import java.math.BigDecimal;
import java.time.LocalDate;
public record AcertoResponse(String dePessoa, String paraPessoa, BigDecimal valor, LocalDate data, String observacao) {}
