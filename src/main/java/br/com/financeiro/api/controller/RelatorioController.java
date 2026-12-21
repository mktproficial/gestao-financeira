package br.com.financeiro.api.controller;
import br.com.financeiro.api.dto.input.RelatorioMovimentacoesRequest;
import br.com.financeiro.api.dto.input.RelatorioResumoMensalRequest;
import br.com.financeiro.api.dto.output.RelatorioGeradoResponse;
import br.com.financeiro.relatorio.RelatorioService;
import jakarta.validation.Valid;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.file.Files;
import java.nio.file.Path;

@RestController
@RequestMapping("/api/relatorios")
public class RelatorioController {
    private final RelatorioService service;
    public RelatorioController(RelatorioService service){ this.service = service; }

    @PostMapping("/movimentacoes")
    public ResponseEntity<RelatorioGeradoResponse> gerarMovimentacoes(@Valid @RequestBody RelatorioMovimentacoesRequest req) throws Exception {
        String formato = req.formato() == null ? "" : req.formato().trim().toUpperCase();
        Path out;
        String tipo;
        if ("PDF".equals(formato)) {
            out = service.exportarMovimentacoesPdf(req.inicio(), req.fim(), req.pessoaId(), req.grupoId(), req.porCaixa());
            tipo = "PDF";
        } else if ("EXCEL".equals(formato) || "XLSX".equals(formato)) {
            out = service.exportarMovimentacoesExcel(req.inicio(), req.fim(), req.pessoaId(), req.grupoId(), req.porCaixa());
            tipo = "EXCEL";
        } else {
            throw new IllegalArgumentException("Formato inválido. Use PDF ou EXCEL.");
        }
        String nome = out.getFileName().toString();
        return ResponseEntity.status(201).body(new RelatorioGeradoResponse(nome, tipo, "/api/relatorios/arquivos/" + nome));
    }

    @PostMapping("/resumo-mensal")
    public ResponseEntity<RelatorioGeradoResponse> gerarResumoMensal(@Valid @RequestBody RelatorioResumoMensalRequest req) throws Exception {
        Path out = service.exportarResumoMensalPdf(req.mes());
        String nome = out.getFileName().toString();
        return ResponseEntity.status(201).body(new RelatorioGeradoResponse(nome, "PDF", "/api/relatorios/arquivos/" + nome));
    }

    @GetMapping("/arquivos/{nomeArquivo:.+}")
    public ResponseEntity<Resource> download(@PathVariable String nomeArquivo) throws Exception {
        Path arquivo = service.resolverArquivoSeguro(nomeArquivo);
        if (!Files.exists(arquivo)) return ResponseEntity.notFound().build();
        String contentType = Files.probeContentType(arquivo);
        if (contentType == null) contentType = nomeArquivo.endsWith(".pdf") ? "application/pdf" : "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
        Resource resource = new FileSystemResource(arquivo);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + arquivo.getFileName().toString() + "\"")
                .contentType(MediaType.parseMediaType(contentType))
                .contentLength(Files.size(arquivo))
                .body(resource);
    }
}
