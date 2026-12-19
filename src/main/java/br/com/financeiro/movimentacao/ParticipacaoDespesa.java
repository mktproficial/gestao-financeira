package br.com.financeiro.movimentacao;
import br.com.financeiro.common.BaseEntity;
import br.com.financeiro.pessoa.Pessoa;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name="participacoes_despesa")
public class ParticipacaoDespesa extends BaseEntity {
    @ManyToOne(optional=false, fetch=FetchType.LAZY) @JoinColumn(name="movimentacao_id")
    private Movimentacao movimentacao;
    @ManyToOne(optional=false, fetch=FetchType.LAZY) @JoinColumn(name="pessoa_id")
    private Pessoa pessoa;
    @Column(name="valor_responsabilidade", nullable=false, precision=19, scale=2)
    private BigDecimal valorResponsabilidade;
    @Column(name="percentual", precision=7, scale=4)
    private BigDecimal percentual;
    @Column(name="valor_pago", nullable=false, precision=19, scale=2)
    private BigDecimal valorPago = BigDecimal.ZERO;
    public Movimentacao getMovimentacao(){return movimentacao;} public void setMovimentacao(Movimentacao movimentacao){this.movimentacao=movimentacao;}
    public Pessoa getPessoa(){return pessoa;} public void setPessoa(Pessoa pessoa){this.pessoa=pessoa;}
    public BigDecimal getValorResponsabilidade(){return valorResponsabilidade;} public void setValorResponsabilidade(BigDecimal valorResponsabilidade){this.valorResponsabilidade=valorResponsabilidade;}
    public BigDecimal getPercentual(){return percentual;} public void setPercentual(BigDecimal percentual){this.percentual=percentual;}
    public BigDecimal getValorPago(){return valorPago;} public void setValorPago(BigDecimal valorPago){this.valorPago=valorPago;}
}
