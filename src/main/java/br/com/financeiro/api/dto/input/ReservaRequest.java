package br.com.financeiro.api.dto.input;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
public record ReservaRequest(@NotBlank @Size(max=120) String nome, String descricao, String pessoaId, String grupoId, BigDecimal objetivoValor, BigDecimal saldoInicial) {}
