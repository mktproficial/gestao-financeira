package br.com.financeiro.api.controller;
import br.com.financeiro.api.dto.input.RestaurarBackupRequest;
import br.com.financeiro.api.dto.output.BackupResponse;
import br.com.financeiro.backup.BackupHistorico;
import br.com.financeiro.backup.BackupService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/backups")
public class BackupController {
    private final BackupService service;
    public BackupController(BackupService service){ this.service = service; }

    @PostMapping
    public ResponseEntity<BackupResponse> criar(){
        BackupHistorico h = service.backupManual();
        return ResponseEntity.created(URI.create("/api/backups/" + h.getId())).body(toResp(h));
    }

    @GetMapping
    public List<BackupResponse> listar(){
        return service.listar().stream().map(this::toResp).toList();
    }

    @GetMapping("/{id}")
    public BackupResponse buscar(@PathVariable String id){ return toResp(service.buscar(id)); }

    @PostMapping("/restaurar")
    public ResponseEntity<Void> restaurar(@Valid @RequestBody RestaurarBackupRequest req){
        service.restaurarPorId(req.backupId(), req.confirmado(), req.confirmacaoTexto());
        return ResponseEntity.noContent().build();
    }

    private BackupResponse toResp(BackupHistorico h){
        String nome = h.getCaminhoArquivo() == null ? null : java.nio.file.Path.of(h.getCaminhoArquivo()).getFileName().toString();
        return new BackupResponse(h.getId(), nome, h.getTipo(), h.getTamanhoBytes(), h.getStatus(), h.getMensagem(), h.getCriadoEm());
    }
}
