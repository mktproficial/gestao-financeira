package br.com.financeiro.api.dto.input;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
public record RelatorioMovimentacoesRequest(
        @NotNull LocalDate inicio,
        @NotNull LocalDate fim,
        String pessoaId,
        String grupoId,
        boolean porCaixa,
        @NotNull String formato // PDF ou EXCEL
) {}
