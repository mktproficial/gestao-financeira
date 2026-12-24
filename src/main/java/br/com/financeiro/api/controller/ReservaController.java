package br.com.financeiro.api.controller;

import br.com.financeiro.api.dto.input.MovimentacaoReservaRequest;
import br.com.financeiro.api.dto.input.ReservaRequest;
import br.com.financeiro.api.dto.input.ReservaUpdateRequest;
import br.com.financeiro.api.dto.output.MovimentacaoReservaResponse;
import br.com.financeiro.api.dto.output.ReservaResponse;
import br.com.financeiro.perfil.PerfilPrincipalService;
import br.com.financeiro.reserva.ReservaFinanceiraService;
import br.com.financeiro.reserva.ReservaResumo;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/reservas")
public class ReservaController {
    private final ReservaFinanceiraService service;
    private final PerfilPrincipalService perfilService;

    public ReservaController(ReservaFinanceiraService service, PerfilPrincipalService perfilService) {
        this.service = service;
        this.perfilService = perfilService;
    }

    @PostMapping
    public ResponseEntity<ReservaResponse> criar(@Valid @RequestBody ReservaRequest req) {
        String pessoaId = req.pessoaId();
        if ((pessoaId == null || pessoaId.isBlank()) && (req.grupoId() == null || req.grupoId().isBlank())) {
            pessoaId = perfilService.resolverPessoaId(null);
        }
        var r = service.criar(req.nome(), req.descricao(), pessoaId, req.grupoId(), req.objetivoValor(), req.saldoInicial());
        var resp = service.listar().stream().filter(x -> x.id.equals(r.getId())).findFirst()
                .orElseGet(() -> service.toResumo(r));
        return ResponseEntity.created(URI.create("/api/reservas/" + r.getId())).body(toResp(resp));
    }

    @GetMapping
    public List<ReservaResponse> listar() {
        return service.listar().stream().map(this::toResp).toList();
    }

    @PutMapping("/{id}")
    public ReservaResponse atualizar(@PathVariable String id, @Valid @RequestBody ReservaUpdateRequest req) {
        service.atualizar(id, req.nome(), req.descricao(), req.objetivoValor());
        var resp = service.listar().stream().filter(x -> x.id.equals(id)).findFirst()
                .orElseThrow();
        return toResp(resp);
    }

    @PatchMapping("/{id}/desativar")
    public ResponseEntity<Void> desativar(@PathVariable String id) {
        service.desativar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/historico")
    public List<MovimentacaoReservaResponse> historico(@PathVariable String id) {
        return service.historico(id).stream()
                .map(h -> new MovimentacaoReservaResponse(h.data, h.tipo, h.valor, h.contaNome, h.observacao)).toList();
    }

    @PostMapping("/{id}/depositos")
    public ResponseEntity<Void> depositar(@PathVariable String id, @Valid @RequestBody MovimentacaoReservaRequest req) {
        service.depositar(id, req.contaId(), req.valor(), req.data(), req.observacao());
        return ResponseEntity.status(201).build();
    }

    @PostMapping("/{id}/retiradas")
    public ResponseEntity<Void> retirar(@PathVariable String id, @Valid @RequestBody MovimentacaoReservaRequest req) {
        service.retirar(id, req.contaId(), req.valor(), req.data(), req.observacao());
        return ResponseEntity.status(201).build();
    }

    private ReservaResponse toResp(ReservaResumo r) {
        return new ReservaResponse(r.id, r.nome, r.descricao, r.nomeDono, r.saldo, r.objetivoValor, r.percentualAtingido, r.ativa);
    }
}
