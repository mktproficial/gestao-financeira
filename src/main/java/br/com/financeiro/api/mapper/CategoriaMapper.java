package br.com.financeiro.api.mapper;

import br.com.financeiro.api.dto.output.CategoriaResponse;
import br.com.financeiro.categoria.Categoria;
import org.springframework.stereotype.Component;

@Component
public class CategoriaMapper {
    public CategoriaResponse toResponse(Categoria c) {
        return new CategoriaResponse(
                c.getId(),
                c.getNome(),
                c.getTipo(),
                c.getParent() != null ? c.getParent().getId() : null,
                c.isAtiva(),
                c.isPadrao(),
                c.getCor(),
                c.getLimiteMensal()
        );
    }
}
