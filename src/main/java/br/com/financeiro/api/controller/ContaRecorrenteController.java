package br.com.financeiro.api.controller;
import br.com.financeiro.api.dto.input.ContaRecorrenteRequest;
import br.com.financeiro.api.dto.output.ContaRecorrenteResponse;
import br.com.financeiro.api.dto.output.LancamentoRecorrenteResponse;
import br.com.financeiro.recorrencia.RecorrenciaService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI; import java.time.LocalDate; import java.util.List;
@RestController
@RequestMapping("/api/contas-recorrentes")
public class ContaRecorrenteController {
    private final RecorrenciaService service;
    public ContaRecorrenteController(RecorrenciaService service){ this.service=service; }
    @PostMapping
    public ResponseEntity<ContaRecorrenteResponse> criar(@Valid @RequestBody ContaRecorrenteRequest req){
        var c = service.criar(req.nome(), req.tipo(), req.valorPrevisto(), req.categoriaId(), req.pessoaId(), req.contaId(), req.grupoId(), req.periodicidade(), req.intervaloDias(), req.diaVencimento(), req.dataInicio(), req.dataFim());
        return ResponseEntity.created(URI.create("/api/contas-recorrentes/"+c.getId())).body(toResp(c));
    }
    @GetMapping
    public List<ContaRecorrenteResponse> listar(){ return service.listar().stream().map(this::toResp).toList(); }
    @GetMapping("/{id}")
    public ContaRecorrenteResponse buscar(@PathVariable String id){ return toResp(service.buscar(id)); }
    @GetMapping("/{id}/lancamentos")
    public List<LancamentoRecorrenteResponse> lancamentos(@PathVariable String id){
        return service.listarLancamentos(id).stream().map(l -> new LancamentoRecorrenteResponse(l.getId(), l.getContaRecorrente().getNome(), l.getCompetencia(), l.getDataPrevista(), l.getValorPrevisto(), l.getStatus())).toList();
    }
    @GetMapping("/lancamentos/pendentes")
    public List<LancamentoRecorrenteResponse> pendentes(){ return service.listarPendentes().stream().map(l -> new LancamentoRecorrenteResponse(l.id, l.recorrenciaNome, l.competencia, l.dataPrevista, l.valorPrevisto, l.status)).toList(); }
    @PostMapping("/gerar-lancamentos")
    public ResponseEntity<Integer> gerar(@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate ate){
        return ResponseEntity.ok(service.gerarLancamentosPendentes(ate));
    }
    @PostMapping("/lancamentos/{id}/confirmar-pagamento")
    public ResponseEntity<Void> confirmar(@PathVariable String id, @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate dataPagamento){
        service.confirmarPagamento(id, dataPagamento); return ResponseEntity.noContent().build();
    }
    @PatchMapping("/{id}/pausar")
    public ResponseEntity<Void> pausar(@PathVariable String id){ service.pausar(id); return ResponseEntity.noContent().build(); }
    @PatchMapping("/{id}/reativar")
    public ResponseEntity<Void> reativar(@PathVariable String id){ service.reativar(id); return ResponseEntity.noContent().build(); }
    @PatchMapping("/{id}/encerrar")
    public ResponseEntity<Void> encerrar(@PathVariable String id, @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate fim){ service.encerrar(id, fim); return ResponseEntity.noContent().build(); }
    private ContaRecorrenteResponse toResp(br.com.financeiro.recorrencia.ContaRecorrente c){
        return new ContaRecorrenteResponse(c.getId(), c.getNome(), c.getTipo(), c.getValorPrevisto(), c.getCategoria()!=null?c.getCategoria().getId():null,
                c.getPessoa()!=null?c.getPessoa().getId():null, c.getConta()!=null?c.getConta().getId():null, c.getGrupo()!=null?c.getGrupo().getId():null,
                c.getPeriodicidade(), c.getIntervaloDias(), c.getDiaVencimento(), c.getDataInicio(), c.getDataFim(), c.isAtiva());
    }
}
