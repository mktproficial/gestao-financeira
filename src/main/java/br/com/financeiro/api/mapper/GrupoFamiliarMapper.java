package br.com.financeiro.api.mapper;
import br.com.financeiro.api.dto.output.GrupoFamiliarResponse;
import br.com.financeiro.api.dto.output.GrupoMembroResponse;
import br.com.financeiro.familia.GrupoFamiliar;
import br.com.financeiro.familia.GrupoMembro;
import org.springframework.stereotype.Component;
@Component
public class GrupoFamiliarMapper {
    public GrupoFamiliarResponse toResponse(GrupoFamiliar g){
        return new GrupoFamiliarResponse(g.getId(), g.getNome(), g.getDescricao(), g.isAtivo());
    }
    public GrupoMembroResponse toResponse(GrupoMembro m){
        return new GrupoMembroResponse(m.getId(), m.getPessoa().getId(), m.getPessoa().getNome(), m.isAtivo(), m.getDataEntrada(), m.getDataSaida());
    }
}
