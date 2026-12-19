package br.com.financeiro.auditoria;

import br.com.financeiro.common.BaseEntity;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "auditoria")
public class Auditoria extends BaseEntity {
    @Column(nullable = false, length = 80)
    private String entidade;
    @Column(name = "entidade_id", nullable = false, length = 36)
    private String entidadeId;
    @Column(nullable = false, length = 30)
    private String operacao;
    @Column(name = "valores_anteriores", columnDefinition = "JSON")
    private String valoresAnteriores;
    @Column(name = "valores_posteriores", columnDefinition = "JSON")
    private String valoresPosteriores;
    @Column(columnDefinition = "TEXT")
    private String justificativa;
    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora;

    @PrePersist
    @Override
    public void prePersist() {
        super.prePersist();
        if (dataHora == null) dataHora = LocalDateTime.now();
    }

    public String getEntidade() { return entidade; }
    public void setEntidade(String entidade) { this.entidade = entidade; }
    public String getEntidadeId() { return entidadeId; }
    public void setEntidadeId(String entidadeId) { this.entidadeId = entidadeId; }
    public String getOperacao() { return operacao; }
    public void setOperacao(String operacao) { this.operacao = operacao; }
    public String getValoresAnteriores() { return valoresAnteriores; }
    public void setValoresAnteriores(String valoresAnteriores) { this.valoresAnteriores = valoresAnteriores; }
    public String getValoresPosteriores() { return valoresPosteriores; }
    public void setValoresPosteriores(String valoresPosteriores) { this.valoresPosteriores = valoresPosteriores; }
    public String getJustificativa() { return justificativa; }
    public void setJustificativa(String justificativa) { this.justificativa = justificativa; }
    public LocalDateTime getDataHora() { return dataHora; }
    public void setDataHora(LocalDateTime dataHora) { this.dataHora = dataHora; }
}
