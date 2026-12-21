package br.com.financeiro.api.dto.output;
import java.math.BigDecimal;
import java.time.LocalDate;
public record ContaFinanceiraResponse(String id, String nome, String tipo, String instituicao, String proprietario, String proprietarioTipo,
                                      BigDecimal saldoInicial, BigDecimal saldoAtual, LocalDate dataReferenciaSaldo, boolean ativa, boolean permiteSaldoNegativo) {}
