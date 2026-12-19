package br.com.financeiro.familia;

import br.com.financeiro.common.BaseEntity;
import jakarta.persistence.*;

@Entity
@Table(name = "grupos_familiares")
public class GrupoFamiliar extends BaseEntity {
    @Column(nullable = false, length = 120)
    private String nome;
    @Column(columnDefinition = "TEXT")
    private String descricao;
    @Column(nullable = false)
    private boolean ativo = true;

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }
}
