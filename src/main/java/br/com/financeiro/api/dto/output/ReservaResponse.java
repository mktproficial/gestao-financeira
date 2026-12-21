package br.com.financeiro.api.dto.output;
import java.math.BigDecimal;
public record ReservaResponse(String id, String nome, String nomeDono, BigDecimal saldo, BigDecimal objetivoValor, boolean ativa) {}
