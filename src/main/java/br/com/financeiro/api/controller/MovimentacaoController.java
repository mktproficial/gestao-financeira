package br.com.financeiro.api.controller;
import br.com.financeiro.api.dto.input.AcertoRequest;
import br.com.financeiro.api.dto.input.MovimentacaoRequest;
import br.com.financeiro.api.dto.output.AcertoResponse;
import br.com.financeiro.api.dto.output.MovimentacaoResponse;
import br.com.financeiro.api.dto.output.ParticipacaoResponse;
import br.com.financeiro.common.TipoMovimentacao;
import br.com.financeiro.movimentacao.MovimentacaoService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.time.LocalDate;
import java.util.List;
@RestController
@RequestMapping("/api/movimentacoes")
public class MovimentacaoController {
    private final MovimentacaoService service;
    public MovimentacaoController(MovimentacaoService service){ this.service=service; }
    @PostMapping
    public ResponseEntity<MovimentacaoResponse> criar(@Valid @RequestBody MovimentacaoRequest req){
        List<MovimentacaoService.RateioItem> rateios = null;
        if (req.rateios() != null) {
            rateios = req.rateios().stream().map(r -> { var it = new MovimentacaoService.RateioItem(); it.pessoaId=r.pessoaId(); it.valor=r.valor(); it.percentual=r.percentual(); return it; }).toList();
        }
        var m = service.registrar(req.tipo(), req.descricao(), req.valor(), req.dataCompetencia(), req.dataPagamentoRecebimento(),
                req.categoriaId(), req.subcategoriaId(), req.pessoaId(), req.contaId(), req.grupoId(), req.formaPagamento(), req.observacoes(),
                req.status(), rateios, req.modoRateio());
        var r = service.buscarResumo(m.getId());
        return ResponseEntity.created(URI.create("/api/movimentacoes/"+r.id)).body(toResp(r));
    }
    @GetMapping
    public List<MovimentacaoResponse> listar(@RequestParam(required=false) String pessoaId,
                                             @RequestParam(required=false) String grupoId,
                                             @RequestParam(required=false) TipoMovimentacao tipo,
                                             @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate inicio,
                                             @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate fim){
        var list = (pessoaId!=null||grupoId!=null||tipo!=null||inicio!=null||fim!=null)
                ? service.filtrar(pessoaId, grupoId, tipo, inicio!=null?inicio:LocalDate.of(1900,1,1), fim!=null?fim:LocalDate.of(2999,12,31))
                : service.listarRecentes();
        return list.stream().map(this::toResp).toList();
    }
    @GetMapping("/{id}")
    public MovimentacaoResponse buscar(@PathVariable String id){ return toResp(service.buscarResumo(id)); }
    @PostMapping("/{id}/cancelar")
    public MovimentacaoResponse cancelar(@PathVariable String id, @RequestParam(required=false) String justificativa){
        service.cancelar(id, justificativa);
        return toResp(service.buscarResumo(id));
    }
    @GetMapping("/{id}/participacoes")
    public List<ParticipacaoResponse> participacoes(@PathVariable String id){
        return service.listarParticipacoes(id).stream().map(p -> new ParticipacaoResponse(p.pessoaNome, p.valorResponsabilidade, p.valorPago)).toList();
    }
    @GetMapping("/{id}/acertos")
    public List<AcertoResponse> acertos(@PathVariable String id){
        return service.listarAcertos(id).stream().map(a -> new AcertoResponse(a.dePessoa, a.paraPessoa, a.valor, a.data, a.observacao)).toList();
    }
    @PostMapping("/acertos")
    public ResponseEntity<AcertoResponse> registrarAcerto(@Valid @RequestBody AcertoRequest req){
        var a = service.registrarAcerto(req.movimentacaoId(), req.dePessoaId(), req.paraPessoaId(), req.valor(), req.data(), req.observacao());
        return ResponseEntity.status(201).body(new AcertoResponse(null, null, a.getValor(), a.getData(), a.getObservacao()));
    }
    private MovimentacaoResponse toResp(br.com.financeiro.movimentacao.MovimentacaoResumo r){
        return new MovimentacaoResponse(r.id, r.dataCompetencia, r.dataCaixa, r.tipo, r.descricao, r.valor, r.pessoaNome, r.contaNome, r.categoriaNome, r.status);
    }
}
