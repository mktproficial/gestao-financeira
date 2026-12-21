package br.com.financeiro.api.dto.output;
import java.time.LocalDateTime;
public record BackupResponse(String id, String nomeArquivo, String tipo, Long tamanhoBytes, String status, String mensagem, LocalDateTime criadoEm) {}
