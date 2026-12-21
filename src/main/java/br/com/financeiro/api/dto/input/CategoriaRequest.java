package br.com.financeiro.api.dto.input;
import br.com.financeiro.common.TipoCategoria;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
public record CategoriaRequest(@NotBlank @Size(max=100) String nome, @NotNull TipoCategoria tipo, String parentId) {}
