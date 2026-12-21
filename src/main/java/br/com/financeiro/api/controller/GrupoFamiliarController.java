package br.com.financeiro.api.controller;
import br.com.financeiro.api.dto.input.GrupoFamiliarRequest;
import br.com.financeiro.api.dto.output.GrupoFamiliarResponse;
import br.com.financeiro.api.dto.output.GrupoMembroResponse;
import br.com.financeiro.api.mapper.GrupoFamiliarMapper;
import br.com.financeiro.familia.GrupoFamiliarService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;
@RestController
@RequestMapping("/api/grupos-familiares")
public class GrupoFamiliarController {
    private final GrupoFamiliarService service;
    private final GrupoFamiliarMapper mapper;
    public GrupoFamiliarController(GrupoFamiliarService service, GrupoFamiliarMapper mapper){ this.service=service; this.mapper=mapper; }
    @PostMapping
    public ResponseEntity<GrupoFamiliarResponse> criar(@Valid @RequestBody GrupoFamiliarRequest req){
        var g = service.criar(req.nome(), req.descricao());
        return ResponseEntity.created(URI.create("/api/grupos-familiares/"+g.getId())).body(mapper.toResponse(g));
    }
    @GetMapping
    public List<GrupoFamiliarResponse> listar(){ return service.listar().stream().map(mapper::toResponse).toList(); }
    @GetMapping("/{id}")
    public GrupoFamiliarResponse buscar(@PathVariable String id){ return mapper.toResponse(service.buscar(id)); }
    @PutMapping("/{id}")
    public GrupoFamiliarResponse atualizar(@PathVariable String id, @Valid @RequestBody GrupoFamiliarRequest req){
        return mapper.toResponse(service.atualizar(id, req.nome(), req.descricao()));
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> arquivar(@PathVariable String id){ service.arquivar(id); return ResponseEntity.noContent().build(); }
    @PostMapping("/{id}/membros/{pessoaId}")
    public ResponseEntity<GrupoMembroResponse> adicionarMembro(@PathVariable String id, @PathVariable String pessoaId){
        var m = service.adicionarMembro(id, pessoaId);
        return ResponseEntity.status(201).body(mapper.toResponse(m));
    }
    @DeleteMapping("/{id}/membros/{pessoaId}")
    public ResponseEntity<Void> removerMembro(@PathVariable String id, @PathVariable String pessoaId){
        service.removerMembro(id, pessoaId); return ResponseEntity.noContent().build();
    }
    @GetMapping("/{id}/membros")
    public List<GrupoMembroResponse> membros(@PathVariable String id){ return service.listarMembros(id).stream().map(mapper::toResponse).toList(); }
}
