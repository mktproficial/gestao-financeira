package br.com.financeiro.api.controller;

import br.com.financeiro.api.dto.input.PessoaRequest;
import br.com.financeiro.api.dto.output.PessoaResponse;
import br.com.financeiro.api.mapper.PessoaMapper;
import br.com.financeiro.pessoa.PessoaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/pessoas")
public class PessoaController {
    private final PessoaService service;
    private final PessoaMapper mapper;

    public PessoaController(PessoaService service, PessoaMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @PostMapping
    public ResponseEntity<PessoaResponse> criar(@Valid @RequestBody PessoaRequest req) {
        var saved = service.cadastrar(req.nome(), req.apelido(), req.telefone(), req.observacoes());
        return ResponseEntity.created(URI.create("/api/pessoas/" + saved.getId())).body(mapper.toResponse(saved));
    }

    @GetMapping
    public List<PessoaResponse> listar(@RequestParam(required = false) String nome) {
        var list = (nome == null || nome.isBlank()) ? service.listarTodas() : service.pesquisarPorNome(nome);
        return list.stream().map(mapper::toResponse).toList();
    }

    @GetMapping("/{id}")
    public PessoaResponse buscar(@PathVariable String id) {
        return mapper.toResponse(service.buscarPorId(id));
    }

    @PutMapping("/{id}")
    public PessoaResponse atualizar(@PathVariable String id, @Valid @RequestBody PessoaRequest req) {
        return mapper.toResponse(service.atualizar(id, req.nome(), req.apelido(), req.telefone(), req.observacoes()));
    }

    @PatchMapping("/{id}/desativar")
    public ResponseEntity<Void> desativar(@PathVariable String id) {
        service.desativar(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/reativar")
    public ResponseEntity<Void> reativar(@PathVariable String id) {
        service.reativar(id);
        return ResponseEntity.noContent().build();
    }
}
