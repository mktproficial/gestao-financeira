package br.com.financeiro.categoria;

import br.com.financeiro.common.BaseEntity;
import br.com.financeiro.common.TipoCategoria;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "categorias")
public class Categoria extends BaseEntity {
    @Column(nullable = false, length = 100)
    private String nome;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoCategoria tipo;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private Categoria parent;
    @Column(nullable = false)
    private boolean ativa = true;
    @Column(nullable = false)
    private boolean padrao = false;
    @Column(length = 20)
    private String cor;
    @Column(name = "limite_mensal", precision = 19, scale = 2)
    private BigDecimal limiteMensal;

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public TipoCategoria getTipo() { return tipo; }
    public void setTipo(TipoCategoria tipo) { this.tipo = tipo; }
    public Categoria getParent() { return parent; }
    public void setParent(Categoria parent) { this.parent = parent; }
    public boolean isAtiva() { return ativa; }
    public void setAtiva(boolean ativa) { this.ativa = ativa; }
    public boolean isPadrao() { return padrao; }
    public void setPadrao(boolean padrao) { this.padrao = padrao; }
    public String getCor() { return cor; }
    public void setCor(String cor) { this.cor = cor; }
    public BigDecimal getLimiteMensal() { return limiteMensal; }
    public void setLimiteMensal(BigDecimal limiteMensal) { this.limiteMensal = limiteMensal; }
}
