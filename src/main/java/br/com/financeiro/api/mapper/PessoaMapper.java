package br.com.financeiro.api.mapper;

import br.com.financeiro.api.dto.output.PessoaResponse;
import br.com.financeiro.pessoa.Pessoa;
import org.springframework.stereotype.Component;

@Component
public class PessoaMapper {
    public PessoaResponse toResponse(Pessoa p) {
        return new PessoaResponse(p.getId(), p.getNome(), p.getApelido(), p.getTelefone(), p.getObservacoes(), p.isAtivo());
    }
}
