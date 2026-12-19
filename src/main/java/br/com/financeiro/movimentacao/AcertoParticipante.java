package br.com.financeiro.movimentacao;
import br.com.financeiro.common.BaseEntity;
import br.com.financeiro.conta.ContaFinanceira;
import br.com.financeiro.pessoa.Pessoa;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name="acertos_participantes")
public class AcertoParticipante extends BaseEntity {
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="movimentacao_id")
    private Movimentacao movimentacao;
    @ManyToOne(optional=false, fetch=FetchType.LAZY) @JoinColumn(name="de_pessoa_id")
    private Pessoa dePessoa;
    @ManyToOne(optional=false, fetch=FetchType.LAZY) @JoinColumn(name="para_pessoa_id")
    private Pessoa paraPessoa;
    @Column(nullable=false, precision=19, scale=2)
    private BigDecimal valor;
    @Column(nullable=false)
    private LocalDate data;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="conta_origem_id")
    private ContaFinanceira contaOrigem;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="conta_destino_id")
    private ContaFinanceira contaDestino;
    @Column(columnDefinition="TEXT")
    private String observacao;
    public Movimentacao getMovimentacao(){return movimentacao;} public void setMovimentacao(Movimentacao movimentacao){this.movimentacao=movimentacao;}
    public Pessoa getDePessoa(){return dePessoa;} public void setDePessoa(Pessoa dePessoa){this.dePessoa=dePessoa;}
    public Pessoa getParaPessoa(){return paraPessoa;} public void setParaPessoa(Pessoa paraPessoa){this.paraPessoa=paraPessoa;}
    public BigDecimal getValor(){return valor;} public void setValor(BigDecimal valor){this.valor=valor;}
    public LocalDate getData(){return data;} public void setData(LocalDate data){this.data=data;}
    public ContaFinanceira getContaOrigem(){return contaOrigem;} public void setContaOrigem(ContaFinanceira contaOrigem){this.contaOrigem=contaOrigem;}
    public ContaFinanceira getContaDestino(){return contaDestino;} public void setContaDestino(ContaFinanceira contaDestino){this.contaDestino=contaDestino;}
    public String getObservacao(){return observacao;} public void setObservacao(String observacao){this.observacao=observacao;}
}
