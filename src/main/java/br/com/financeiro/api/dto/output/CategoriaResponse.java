package br.com.financeiro.api.dto.output;

import br.com.financeiro.common.TipoCategoria;
import java.math.BigDecimal;

public record CategoriaResponse(
        String id,
        String nome,
        TipoCategoria tipo,
        String parentId,
        boolean ativa,
        boolean padrao,
        String cor,
        BigDecimal limiteMensal
) {}
