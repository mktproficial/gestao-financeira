package br.com.financeiro.api.dto.input;
import jakarta.validation.constraints.NotNull;
import java.time.YearMonth;
public record RelatorioResumoMensalRequest(@NotNull YearMonth mes) {}
