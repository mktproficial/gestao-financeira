package br.com.financeiro.backup;
import br.com.financeiro.common.BaseEntity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="backup_historico")
public class BackupHistorico extends BaseEntity {
    @Column(name="caminho_arquivo", nullable=false, length=500) private String caminhoArquivo;
    @Column(nullable=false,length=20) private String tipo;
    @Column(name="tamanho_bytes") private Long tamanhoBytes;
    @Column(nullable=false,length=20) private String status;
    @Column(columnDefinition="TEXT") private String mensagem;
    @Column(name="criado_em", nullable=false) private LocalDateTime criadoEm;
    @PrePersist @Override public void prePersist(){ super.prePersist(); if (criadoEm==null) criadoEm=LocalDateTime.now(); }
    public String getCaminhoArquivo(){return caminhoArquivo;} public void setCaminhoArquivo(String caminhoArquivo){this.caminhoArquivo=caminhoArquivo;}
    public String getTipo(){return tipo;} public void setTipo(String tipo){this.tipo=tipo;}
    public Long getTamanhoBytes(){return tamanhoBytes;} public void setTamanhoBytes(Long tamanhoBytes){this.tamanhoBytes=tamanhoBytes;}
    public String getStatus(){return status;} public void setStatus(String status){this.status=status;}
    public String getMensagem(){return mensagem;} public void setMensagem(String mensagem){this.mensagem=mensagem;}
    public LocalDateTime getCriadoEm(){return criadoEm;} public void setCriadoEm(LocalDateTime criadoEm){this.criadoEm=criadoEm;}
}
