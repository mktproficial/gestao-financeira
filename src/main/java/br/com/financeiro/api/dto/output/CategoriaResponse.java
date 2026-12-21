package br.com.financeiro.api.dto.output;
import br.com.financeiro.common.TipoCategoria;
public record CategoriaResponse(String id, String nome, TipoCategoria tipo, String parentId, boolean ativa, boolean padrao) {}
