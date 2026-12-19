package br.com.financeiro.recorrencia;
import br.com.financeiro.common.BaseEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
@Entity @Table(name="lancamentos_recorrentes")
public class LancamentoRecorrente extends BaseEntity {
    @ManyToOne(optional=false,fetch=FetchType.LAZY) @JoinColumn(name="conta_recorrente_id") private ContaRecorrente contaRecorrente;
    @Column(nullable=false,length=7) private String competencia;
    @Column(name="data_prevista",nullable=false) private LocalDate dataPrevista;
    @Column(name="valor_previsto",nullable=false,precision=19,scale=2) private BigDecimal valorPrevisto;
    @Column(nullable=false,length=20) private String status; // PENDENTE,GERADO,PAGO,CANCELADO,IGNORADO
    @Column(name="movimentacao_id",length=36) private String movimentacaoId;
    public ContaRecorrente getContaRecorrente(){return contaRecorrente;} public void setContaRecorrente(ContaRecorrente contaRecorrente){this.contaRecorrente=contaRecorrente;}
    public String getCompetencia(){return competencia;} public void setCompetencia(String competencia){this.competencia=competencia;}
    public LocalDate getDataPrevista(){return dataPrevista;} public void setDataPrevista(LocalDate dataPrevista){this.dataPrevista=dataPrevista;}
    public BigDecimal getValorPrevisto(){return valorPrevisto;} public void setValorPrevisto(BigDecimal valorPrevisto){this.valorPrevisto=valorPrevisto;}
    public String getStatus(){return status;} public void setStatus(String status){this.status=status;}
    public String getMovimentacaoId(){return movimentacaoId;} public void setMovimentacaoId(String movimentacaoId){this.movimentacaoId=movimentacaoId;}
}
