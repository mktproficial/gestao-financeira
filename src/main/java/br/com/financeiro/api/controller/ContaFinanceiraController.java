package br.com.financeiro.api.controller;

import br.com.financeiro.api.dto.input.ContaFinanceiraRequest;
import br.com.financeiro.api.dto.input.ContaFinanceiraUpdateRequest;
import br.com.financeiro.api.dto.output.ContaFinanceiraResponse;
import br.com.financeiro.api.mapper.ContaFinanceiraMapper;
import br.com.financeiro.conta.ContaFinanceiraService;
import br.com.financeiro.perfil.PerfilPrincipalService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/contas")
public class ContaFinanceiraController {
    private final ContaFinanceiraService service;
    private final ContaFinanceiraMapper mapper;
    private final PerfilPrincipalService perfilService;

    public ContaFinanceiraController(ContaFinanceiraService service, ContaFinanceiraMapper mapper, PerfilPrincipalService perfilService) {
        this.service = service;
        this.mapper = mapper;
        this.perfilService = perfilService;
    }

    @PostMapping
    public ResponseEntity<ContaFinanceiraResponse> criar(@Valid @RequestBody ContaFinanceiraRequest req) {
        String pessoaId = req.pessoaId();
        if ((pessoaId == null || pessoaId.isBlank()) && (req.grupoId() == null || req.grupoId().isBlank())) {
            pessoaId = perfilService.resolverPessoaId(null);
        }
        var c = service.criar(req.nome(), req.tipo(), req.instituicao(), pessoaId, req.grupoId(),
                req.saldoInicial(), req.dataReferenciaSaldo(), req.permiteSaldoNegativo());
        var resumo = service.buscarResumo(c.getId());
        return ResponseEntity.created(URI.create("/api/contas/" + c.getId())).body(mapper.toResponse(resumo));
    }

    @GetMapping
    public List<ContaFinanceiraResponse> listar(@RequestParam(required = false) String pessoaId) {
        var list = (pessoaId != null && !pessoaId.isBlank())
                ? service.listarPorPessoa(pessoaId).stream().map(c -> service.buscarResumo(c.getId())).toList()
                : service.listarResumos();
        return list.stream().map(mapper::toResponse).toList();
    }

    @GetMapping("/{id}")
    public ContaFinanceiraResponse buscar(@PathVariable String id) {
        return mapper.toResponse(service.buscarResumo(id));
    }

    @GetMapping("/{id}/saldo")
    public BigDecimal saldo(@PathVariable String id) {
        return service.calcularSaldo(id);
    }

    @PutMapping("/{id}")
    public ContaFinanceiraResponse atualizar(@PathVariable String id, @Valid @RequestBody ContaFinanceiraUpdateRequest req) {
        service.atualizar(id, req.nome(), req.tipo(), req.instituicao(), req.permiteSaldoNegativo());
        return mapper.toResponse(service.buscarResumo(id));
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
