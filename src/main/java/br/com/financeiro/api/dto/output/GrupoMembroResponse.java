package br.com.financeiro.api.dto.output;
import java.time.LocalDate;
public record GrupoMembroResponse(String id, String pessoaId, String pessoaNome, boolean ativo, LocalDate dataEntrada, LocalDate dataSaida) {}
