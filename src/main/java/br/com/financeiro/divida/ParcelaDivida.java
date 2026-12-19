package br.com.financeiro.divida;
import br.com.financeiro.common.BaseEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
@Entity @Table(name="parcelas_divida")
public class ParcelaDivida extends BaseEntity {
    @ManyToOne(optional=false,fetch=FetchType.LAZY) @JoinColumn(name="divida_id") private Divida divida;
    @Column(name="numero_parcela",nullable=false) private int numeroParcela;
    @Column(name="valor_parcela",nullable=false,precision=19,scale=2) private BigDecimal valorParcela;
    @Column(name="data_vencimento",nullable=false) private LocalDate dataVencimento;
    @Column(nullable=false,length=20) private String status; // PENDENTE,PAGA,ATRASADA,PARCIAL
    @Column(name="valor_pago",nullable=false,precision=19,scale=2) private BigDecimal valorPago = BigDecimal.ZERO;
    public Divida getDivida(){return divida;} public void setDivida(Divida divida){this.divida=divida;}
    public int getNumeroParcela(){return numeroParcela;} public void setNumeroParcela(int numeroParcela){this.numeroParcela=numeroParcela;}
    public BigDecimal getValorParcela(){return valorParcela;} public void setValorParcela(BigDecimal valorParcela){this.valorParcela=valorParcela;}
    public LocalDate getDataVencimento(){return dataVencimento;} public void setDataVencimento(LocalDate dataVencimento){this.dataVencimento=dataVencimento;}
    public String getStatus(){return status;} public void setStatus(String status){this.status=status;}
    public BigDecimal getValorPago(){return valorPago;} public void setValorPago(BigDecimal valorPago){this.valorPago=valorPago;}
}
