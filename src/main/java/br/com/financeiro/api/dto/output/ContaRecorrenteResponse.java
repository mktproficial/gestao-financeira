package br.com.financeiro.api.dto.output;
import java.math.BigDecimal;
import java.time.LocalDate;
public record ContaRecorrenteResponse(String id, String nome, String tipo, BigDecimal valorPrevisto, String categoriaId, String pessoaId, String contaId, String grupoId,
                                      String periodicidade, Integer intervaloDias, Integer diaVencimento, LocalDate dataInicio, LocalDate dataFim, boolean ativa) {}
