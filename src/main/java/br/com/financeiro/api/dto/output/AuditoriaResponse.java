package br.com.financeiro.api.dto.output;
import java.time.LocalDateTime;
public record AuditoriaResponse(String id, String entidade, String entidadeId, String operacao, String valoresAnteriores, String valoresPosteriores, String justificativa, LocalDateTime dataHora) {}
