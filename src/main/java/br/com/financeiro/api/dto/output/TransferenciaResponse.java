package br.com.financeiro.api.dto.output;
import java.math.BigDecimal;
import java.time.LocalDate;
public record TransferenciaResponse(String id, LocalDate dataTransferencia, String contaOrigemNome, String contaDestinoNome, BigDecimal valor, String observacao, String status) {}
