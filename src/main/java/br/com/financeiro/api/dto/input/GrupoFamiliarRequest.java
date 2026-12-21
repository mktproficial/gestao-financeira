package br.com.financeiro.api.dto.input;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
public record GrupoFamiliarRequest(@NotBlank @Size(max=120) String nome, String descricao) {}
