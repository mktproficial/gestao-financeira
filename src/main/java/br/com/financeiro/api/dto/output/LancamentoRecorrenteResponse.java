package br.com.financeiro.api.dto.output;
import java.math.BigDecimal; import java.time.LocalDate;
public record LancamentoRecorrenteResponse(String id, String recorrenciaNome, String competencia, LocalDate dataPrevista, BigDecimal valorPrevisto, String status) {}
