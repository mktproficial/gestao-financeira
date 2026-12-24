package br.com.financeiro.api.controller;

import br.com.financeiro.api.dto.output.DashboardResumoResponse;
import br.com.financeiro.api.dto.output.EvolucaoMensalItemResponse;
import br.com.financeiro.relatorio.DashboardService;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;
import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
    private final DashboardService service;

    public DashboardController(DashboardService service) {
        this.service = service;
    }

    @GetMapping("/resumo")
    public DashboardResumoResponse resumo(@RequestParam(required = false) Integer ano,
                                          @RequestParam(required = false) Integer mes,
                                          @RequestParam(required = false, defaultValue = "false") boolean porCaixa) {
        YearMonth atual = YearMonth.now();
        YearMonth competencia = YearMonth.of(ano != null ? ano : atual.getYear(), mes != null ? mes : atual.getMonthValue());
        return service.dashboardCompleto(competencia, porCaixa);
    }

    @GetMapping("/evolucao")
    public List<EvolucaoMensalItemResponse> evolucao(@RequestParam(required = false, defaultValue = "6") int meses,
                                                     @RequestParam(required = false) Integer ano,
                                                     @RequestParam(required = false) Integer mes,
                                                     @RequestParam(required = false, defaultValue = "false") boolean porCaixa) {
        YearMonth ate = (ano != null && mes != null) ? YearMonth.of(ano, mes) : YearMonth.now();
        return service.evolucaoMensal(meses, ate, porCaixa);
    }
}
