package br.com.financeiro.api.dto.output;
import java.math.BigDecimal;
import java.time.LocalDate;
public record MovimentacaoResponse(String id, LocalDate dataCompetencia, LocalDate dataCaixa, String tipo, String descricao,
                                   BigDecimal valor, String pessoaNome, String contaNome, String categoriaNome, String status) {}
