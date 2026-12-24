package br.com.financeiro.api.controller;

import br.com.financeiro.api.dto.input.OrcamentoRequest;
import br.com.financeiro.api.dto.output.OrcamentoCategoriaItemResponse;
import br.com.financeiro.api.dto.output.OrcamentoMensalResumoResponse;
import br.com.financeiro.orcamento.OrcamentoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;

@RestController
@RequestMapping("/api/orcamentos")
public class OrcamentoController {
    private final OrcamentoService service;

    public OrcamentoController(OrcamentoService service) {
        this.service = service;
    }

    @GetMapping
    public OrcamentoMensalResumoResponse resumo(@RequestParam(required = false) Integer ano,
                                                @RequestParam(required = false) Integer mes) {
        YearMonth atual = YearMonth.now();
        int a = ano != null ? ano : atual.getYear();
        int m = mes != null ? mes : atual.getMonthValue();
        return service.resumoMensal(a, m);
    }

    @PutMapping
    public OrcamentoCategoriaItemResponse definir(@Valid @RequestBody OrcamentoRequest req) {
        return service.definir(req.categoriaId(), req.ano(), req.mes(), req.valorLimite(), Boolean.TRUE.equals(req.aplicarComoPadrao()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable String id) {
        service.remover(id);
        return ResponseEntity.noContent().build();
    }
}
