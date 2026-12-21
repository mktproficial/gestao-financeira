package br.com.financeiro.api.controller;
import br.com.financeiro.api.dto.input.CancelamentoRequest;
import br.com.financeiro.api.dto.input.DividaRequest;
import br.com.financeiro.api.dto.input.PagamentoDividaRequest;
import br.com.financeiro.api.dto.output.*;
import br.com.financeiro.divida.Divida;
import br.com.financeiro.divida.DividaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/dividas")
public class DividaController {
    private final DividaService service;
    public DividaController(DividaService service){ this.service = service; }

    @PostMapping
    public ResponseEntity<DividaResponse> criar(@Valid @RequestBody DividaRequest req){
        var d = service.criar(req.descricao(), req.tipo(), req.natureza(), req.credor(), req.devedor(), req.pessoaRelacionadaId(),
                req.valorOriginal(), req.taxaJurosMensal(), req.quantidadeParcelas(), req.dataInicio(), req.observacoes());
        return ResponseEntity.created(URI.create("/api/dividas/"+d.getId())).body(toResp(d));
    }

    @GetMapping
    public List<DividaResponse> listar(){ return service.listar().stream().map(this::toResp).toList(); }

    @GetMapping("/{id}")
    public DividaResponse buscar(@PathVariable String id){ return toResp(service.buscar(id)); }

    @GetMapping("/{id}/parcelas")
    public List<ParcelaDividaResponse> parcelas(@PathVariable String id){
        return service.listarParcelas(id).stream().map(p -> new ParcelaDividaResponse(p.getId(), p.getNumeroParcela(), p.getValorParcela(), p.getDataVencimento(), p.getStatus(), p.getValorPago())).toList();
    }

    @GetMapping("/{id}/pagamentos")
    public List<PagamentoDividaResponse> pagamentos(@PathVariable String id){
        return service.listarPagamentos(id).stream().map(p -> new PagamentoDividaResponse(p.getId(), p.getDivida().getId(),
                p.getParcelaDivida()!=null?p.getParcelaDivida().getId():null, p.getConta()!=null?p.getConta().getId():null,
                p.getDataPagamento(), p.getValorPrincipal(), p.getValorJuros(), p.getValorMulta(), p.getValorDesconto(), p.getValorTotal(), p.getObservacao())).toList();
    }

    @PostMapping("/{id}/pagamentos")
    public ResponseEntity<PagamentoDividaResponse> pagar(@PathVariable String id, @Valid @RequestBody PagamentoDividaRequest req){
        var p = service.registrarPagamento(id, req.parcelaDividaId(), req.contaId(), req.dataPagamento(), req.valorPrincipal(), req.valorJuros(), req.valorMulta(), req.valorDesconto(), req.observacao());
        var body = new PagamentoDividaResponse(p.getId(), id, req.parcelaDividaId(), req.contaId(), p.getDataPagamento(), p.getValorPrincipal(), p.getValorJuros(), p.getValorMulta(), p.getValorDesconto(), p.getValorTotal(), p.getObservacao());
        return ResponseEntity.status(201).body(body);
    }

    @PostMapping("/{id}/cancelar")
    public ResponseEntity<Void> cancelar(@PathVariable String id, @RequestBody(required = false) CancelamentoRequest req){
        service.cancelar(id, req == null ? null : req.justificativa());
        return ResponseEntity.noContent().build();
    }

    private DividaResponse toResp(Divida d){
        return new DividaResponse(d.getId(), d.getDescricao(), d.getTipo(), d.getNatureza(), d.getCredor(), d.getDevedor(),
                d.getPessoaRelacionada()!=null?d.getPessoaRelacionada().getId():null, d.getValorOriginal(), d.getSaldoPendente(), d.getTaxaJurosMensal(),
                d.getQuantidadeParcelas(), d.getDataInicio(), d.getStatus(), d.getObservacoes());
    }
}
