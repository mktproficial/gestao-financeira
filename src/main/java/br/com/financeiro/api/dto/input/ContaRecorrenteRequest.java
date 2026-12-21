package br.com.financeiro.api.dto.input;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
public record ContaRecorrenteRequest(
        @NotBlank @Size(max=120) String nome,
        @NotBlank @Pattern(regexp="ENTRADA|DESPESA") String tipo,
        @NotNull @DecimalMin(value="0.01") BigDecimal valorPrevisto,
        String categoriaId,
        @NotBlank String pessoaId,
        String contaId,
        String grupoId,
        @NotBlank String periodicidade,
        Integer intervaloDias,
        Integer diaVencimento,
        LocalDate dataInicio,
        LocalDate dataFim
) {}
