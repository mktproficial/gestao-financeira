package br.com.financeiro.reserva;
import br.com.financeiro.common.BaseEntity;
import br.com.financeiro.conta.ContaFinanceira;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name="movimentacoes_reserva")
public class MovimentacaoReserva extends BaseEntity {
    @ManyToOne(optional=false, fetch=FetchType.LAZY) @JoinColumn(name="reserva_id")
    private ReservaFinanceira reserva;
    @ManyToOne(optional=false, fetch=FetchType.LAZY) @JoinColumn(name="conta_id")
    private ContaFinanceira conta;
    @Column(nullable=false, length=20)
    private String tipo; // DEPOSITO, RETIRADA
    @Column(nullable=false, precision=19, scale=2)
    private BigDecimal valor;
    @Column(nullable=false)
    private LocalDate data;
    @Column(columnDefinition="TEXT")
    private String observacao;
    public ReservaFinanceira getReserva(){return reserva;} public void setReserva(ReservaFinanceira reserva){this.reserva=reserva;}
    public ContaFinanceira getConta(){return conta;} public void setConta(ContaFinanceira conta){this.conta=conta;}
    public String getTipo(){return tipo;} public void setTipo(String tipo){this.tipo=tipo;}
    public BigDecimal getValor(){return valor;} public void setValor(BigDecimal valor){this.valor=valor;}
    public LocalDate getData(){return data;} public void setData(LocalDate data){this.data=data;}
    public String getObservacao(){return observacao;} public void setObservacao(String observacao){this.observacao=observacao;}
}
