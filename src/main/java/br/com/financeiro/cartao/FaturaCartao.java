package br.com.financeiro.cartao;
import br.com.financeiro.common.BaseEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
@Entity @Table(name="faturas_cartao")
public class FaturaCartao extends BaseEntity {
    @ManyToOne(optional=false, fetch=FetchType.LAZY) @JoinColumn(name="cartao_id") private CartaoCredito cartao;
    @Column(name="competencia_ano", nullable=false) private int competenciaAno;
    @Column(name="competencia_mes", nullable=false) private int competenciaMes;
    @Column(name="data_fechamento", nullable=false) private LocalDate dataFechamento;
    @Column(name="data_vencimento", nullable=false) private LocalDate dataVencimento;
    @Column(name="valor_total", nullable=false, precision=19,scale=2) private BigDecimal valorTotal = BigDecimal.ZERO;
    @Column(name="valor_pago", nullable=false, precision=19,scale=2) private BigDecimal valorPago = BigDecimal.ZERO;
    @Column(nullable=false,length=20) private String status; // ABERTA, FECHADA, PAGA, PARCIAL
    public CartaoCredito getCartao(){return cartao;} public void setCartao(CartaoCredito cartao){this.cartao=cartao;}
    public int getCompetenciaAno(){return competenciaAno;} public void setCompetenciaAno(int competenciaAno){this.competenciaAno=competenciaAno;}
    public int getCompetenciaMes(){return competenciaMes;} public void setCompetenciaMes(int competenciaMes){this.competenciaMes=competenciaMes;}
    public LocalDate getDataFechamento(){return dataFechamento;} public void setDataFechamento(LocalDate dataFechamento){this.dataFechamento=dataFechamento;}
    public LocalDate getDataVencimento(){return dataVencimento;} public void setDataVencimento(LocalDate dataVencimento){this.dataVencimento=dataVencimento;}
    public BigDecimal getValorTotal(){return valorTotal;} public void setValorTotal(BigDecimal valorTotal){this.valorTotal=valorTotal;}
    public BigDecimal getValorPago(){return valorPago;} public void setValorPago(BigDecimal valorPago){this.valorPago=valorPago;}
    public String getStatus(){return status;} public void setStatus(String status){this.status=status;}
    public BigDecimal getSaldoAberto(){ return valorTotal.subtract(valorPago); }
}
