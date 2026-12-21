package br.com.financeiro.api.dto.input;
import jakarta.validation.constraints.NotBlank;
public record RestaurarBackupRequest(@NotBlank String backupId, boolean confirmado, @NotBlank String confirmacaoTexto) {}
