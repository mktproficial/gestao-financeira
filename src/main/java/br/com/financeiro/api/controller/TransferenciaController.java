package br.com.financeiro.api.controller;
import br.com.financeiro.api.dto.input.TransferenciaRequest;
import br.com.financeiro.api.dto.output.TransferenciaResponse;
import br.com.financeiro.conta.TransferenciaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;
@RestController
@RequestMapping("/api/transferencias")
public class TransferenciaController {
    private final TransferenciaService service;
    public TransferenciaController(TransferenciaService service){ this.service=service; }
    @PostMapping
    public ResponseEntity<TransferenciaResponse> transferir(@Valid @RequestBody TransferenciaRequest req){
        var t = service.transferir(req.contaOrigemId(), req.contaDestinoId(), req.valor(), req.data(), req.observacao());
        // reload as resumo via list is heavy; return scalar fields (no lazy access)
        var body = new TransferenciaResponse(t.getId(), t.getDataTransferencia(), null, null, t.getValor(), t.getObservacao(), t.getStatus());
        // fill names from request context by querying resumo list for the origin account
        var lista = service.listarPorConta(req.contaOrigemId());
        var found = lista.stream().filter(x -> x.getId().equals(t.getId())).findFirst().orElse(null);
        if (found != null) body = new TransferenciaResponse(found.getId(), found.getDataTransferencia(), found.getContaOrigemNome(), found.getContaDestinoNome(), found.getValor(), found.getObservacao(), found.getStatus());
        return ResponseEntity.created(URI.create("/api/transferencias/"+t.getId())).body(body);
    }
    @GetMapping
    public List<TransferenciaResponse> listar(@RequestParam String contaId){
        return service.listarPorConta(contaId).stream().map(t -> new TransferenciaResponse(t.getId(), t.getDataTransferencia(), t.getContaOrigemNome(), t.getContaDestinoNome(), t.getValor(), t.getObservacao(), t.getStatus())).toList();
    }
}
