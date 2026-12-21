package br.com.financeiro.api.controller;
import br.com.financeiro.api.dto.output.AuditoriaResponse;
import br.com.financeiro.auditoria.AuditoriaService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/auditoria")
public class AuditoriaController {
    private final AuditoriaService service;
    public AuditoriaController(AuditoriaService service){ this.service = service; }

    @GetMapping
    public List<AuditoriaResponse> listar(@RequestParam(required=false) String entidade, @RequestParam(required=false) String entidadeId){
        var list = (entidade != null && !entidade.isBlank() && entidadeId != null && !entidadeId.isBlank())
                ? service.listarPorEntidade(entidade, entidadeId)
                : service.listarRecentes();
        return list.stream().map(a -> new AuditoriaResponse(a.getId(), a.getEntidade(), a.getEntidadeId(), a.getOperacao(), a.getValoresAnteriores(), a.getValoresPosteriores(), a.getJustificativa(), a.getDataHora())).toList();
    }
}
