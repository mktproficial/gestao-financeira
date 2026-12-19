package br.com.financeiro.pessoa;

import br.com.financeiro.common.BaseEntity;
import jakarta.persistence.*;

@Entity
@Table(name = "pessoas")
public class Pessoa extends BaseEntity {
    @Column(nullable = false, length = 120)
    private String nome;
    @Column(length = 80)
    private String apelido;
    @Column(length = 40)
    private String telefone;
    @Column(columnDefinition = "TEXT")
    private String observacoes;
    @Column(nullable = false)
    private boolean ativo = true;

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getApelido() { return apelido; }
    public void setApelido(String apelido) { this.apelido = apelido; }
    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }
    public String getObservacoes() { return observacoes; }
    public void setObservacoes(String observacoes) { this.observacoes = observacoes; }
    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }

    public String getNomeExibicao() {
        return (apelido != null && !apelido.isBlank()) ? nome + " (" + apelido + ")" : nome;
    }
}
