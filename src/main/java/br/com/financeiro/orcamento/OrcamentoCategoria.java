package br.com.financeiro.orcamento;

import br.com.financeiro.categoria.Categoria;
import br.com.financeiro.common.BaseEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "orcamentos_categoria", uniqueConstraints = {
        @UniqueConstraint(name = "uk_orc_cat_comp", columnNames = {"categoria_id", "competencia_ano", "competencia_mes"})
})
public class OrcamentoCategoria extends BaseEntity {

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    @Column(name = "competencia_ano", nullable = false)
    private int competenciaAno;

    @Column(name = "competencia_mes", nullable = false)
    private int competenciaMes;

    @Column(name = "valor_limite", nullable = false, precision = 19, scale = 2)
    private BigDecimal valorLimite;

    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }
    public int getCompetenciaAno() { return competenciaAno; }
    public void setCompetenciaAno(int competenciaAno) { this.competenciaAno = competenciaAno; }
    public int getCompetenciaMes() { return competenciaMes; }
    public void setCompetenciaMes(int competenciaMes) { this.competenciaMes = competenciaMes; }
    public BigDecimal getValorLimite() { return valorLimite; }
    public void setValorLimite(BigDecimal valorLimite) { this.valorLimite = valorLimite; }
}
