package br.com.financeiro.api.dto.output;
import java.math.BigDecimal;
public record ParticipacaoResponse(String pessoaNome, BigDecimal valorResponsabilidade, BigDecimal valorPago) {}
