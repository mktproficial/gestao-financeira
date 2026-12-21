package br.com.financeiro.api.controller;
import br.com.financeiro.api.dto.input.CompraParceladaRequest;
import br.com.financeiro.api.dto.input.PagamentoParcelaRequest;
import br.com.financeiro.api.dto.output.CompraParceladaResponse;
import br.com.financeiro.api.dto.output.ParcelaResponse;
import br.com.financeiro.parcelamento.Parcela;
import br.com.financeiro.parcelamento.ParcelamentoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/compras-parceladas")
public class CompraParceladaController {
    private final ParcelamentoService service;
    public CompraParceladaController(ParcelamentoService service){ this.service = service; }

    @PostMapping
    public ResponseEntity<CompraParceladaResponse> criar(@Valid @RequestBody CompraParceladaRequest req){
        var c = service.criar(req.descricao(), req.valorTotal(), req.quantidadeParcelas(), req.dataCompra(), req.primeiraCompetencia(),
                req.pessoaId(), req.contaId(), req.cartaoId(), req.categoriaId(), req.grupoId());
        var body = new CompraParceladaResponse(c.getId(), c.getDescricao(), c.getValorTotal(), c.getQuantidadeParcelas(), c.getPessoa().getNome(), c.getDataCompra(), c.getCartaoId());
        return ResponseEntity.created(URI.create("/api/compras-parceladas/"+c.getId())).body(body);
    }

    @GetMapping
    public List<CompraParceladaResponse> listar(){
        return service.listar().stream().map(c -> new CompraParceladaResponse(c.id, c.descricao, c.valorTotal, c.quantidadeParcelas, c.pessoaNome, c.dataCompra, null)).toList();
    }

    @GetMapping("/{id}/parcelas")
    public List<ParcelaResponse> parcelas(@PathVariable String id){
        return service.listarParcelas(id).stream().map(this::toParcela).toList();
    }

    @GetMapping("/parcelas/pendentes")
    public List<ParcelaResponse> pendentes(){
        return service.listarPendentes().stream().map(this::toParcela).toList();
    }

    @PostMapping("/parcelas/{parcelaId}/pagar")
    public ResponseEntity<Void> pagar(@PathVariable String parcelaId, @RequestBody(required = false) PagamentoParcelaRequest req){
        service.pagarParcela(parcelaId, req == null ? null : req.dataPagamento());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/parcelas/{parcelaId}/antecipar")
    public ResponseEntity<Void> antecipar(@PathVariable String parcelaId, @RequestBody(required = false) PagamentoParcelaRequest req){
        service.anteciparParcela(parcelaId, req == null ? null : req.dataPagamento());
        return ResponseEntity.noContent().build();
    }

    private ParcelaResponse toParcela(Parcela p){
        return new ParcelaResponse(p.getId(), p.getCompraParcelada().getId(), p.getNumeroParcela(), p.getValor(), p.getDataVencimento(), p.getDataPagamento(), p.getStatus(), p.getFaturaId());
    }
}
