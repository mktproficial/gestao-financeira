package br.com.financeiro.conta;
import br.com.financeiro.common.BaseEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "transferencias")
public class Transferencia extends BaseEntity {
    @ManyToOne(optional=false, fetch=FetchType.LAZY) @JoinColumn(name="conta_origem_id")
    private ContaFinanceira contaOrigem;
    @ManyToOne(optional=false, fetch=FetchType.LAZY) @JoinColumn(name="conta_destino_id")
    private ContaFinanceira contaDestino;
    @Column(nullable=false, precision=19, scale=2)
    private BigDecimal valor;
    @Column(name="data_transferencia", nullable=false)
    private LocalDate dataTransferencia;
    @Column(columnDefinition="TEXT")
    private String observacao;
    @Column(nullable=false, length=20)
    private String status = "EFETIVADA";

    public ContaFinanceira getContaOrigem(){return contaOrigem;} public void setContaOrigem(ContaFinanceira contaOrigem){this.contaOrigem=contaOrigem;}
    public ContaFinanceira getContaDestino(){return contaDestino;} public void setContaDestino(ContaFinanceira contaDestino){this.contaDestino=contaDestino;}
    public BigDecimal getValor(){return valor;} public void setValor(BigDecimal valor){this.valor=valor;}
    public LocalDate getDataTransferencia(){return dataTransferencia;} public void setDataTransferencia(LocalDate dataTransferencia){this.dataTransferencia=dataTransferencia;}
    public String getObservacao(){return observacao;} public void setObservacao(String observacao){this.observacao=observacao;}
    public String getStatus(){return status;} public void setStatus(String status){this.status=status;}
}
