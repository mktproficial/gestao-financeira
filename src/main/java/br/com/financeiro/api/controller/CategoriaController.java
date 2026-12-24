package br.com.financeiro.api.controller;

import br.com.financeiro.api.dto.input.CategoriaRequest;
import br.com.financeiro.api.dto.input.CategoriaUpdateRequest;
import br.com.financeiro.api.dto.output.CategoriaResponse;
import br.com.financeiro.api.mapper.CategoriaMapper;
import br.com.financeiro.categoria.CategoriaService;
import br.com.financeiro.common.TipoCategoria;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/categorias")
public class CategoriaController {
    private final CategoriaService service;
    private final CategoriaMapper mapper;

    public CategoriaController(CategoriaService service, CategoriaMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @PostMapping
    public ResponseEntity<CategoriaResponse> criar(@Valid @RequestBody CategoriaRequest req) {
        var c = service.criar(req.nome(), req.tipo(), req.parentId(), req.cor(), req.limiteMensal());
        return ResponseEntity.created(URI.create("/api/categorias/" + c.getId())).body(mapper.toResponse(c));
    }

    @GetMapping
    public List<CategoriaResponse> listar(@RequestParam(required = false) TipoCategoria tipo,
                                          @RequestParam(required = false) String parentId,
                                          @RequestParam(required = false, defaultValue = "false") boolean apenasAtivas) {
        var list = (parentId != null && !parentId.isBlank())
                ? service.listarSubcategorias(parentId)
                : (apenasAtivas && tipo != null ? service.listarRaizesAtivas(tipo)
                : (apenasAtivas ? service.listarAtivas()
                : (tipo != null ? service.listarRaizes(tipo) : service.listarRaizes())));
        return list.stream().map(mapper::toResponse).toList();
    }

    @GetMapping("/{id}")
    public CategoriaResponse buscar(@PathVariable String id) {
        return mapper.toResponse(service.buscar(id));
    }

    @PutMapping("/{id}")
    public CategoriaResponse atualizar(@PathVariable String id, @Valid @RequestBody CategoriaUpdateRequest req) {
        return mapper.toResponse(service.atualizar(id, req.nome(), req.cor(), req.limiteMensal()));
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
