package br.com.financeiro.divida;
import br.com.financeiro.common.BaseEntity;
import br.com.financeiro.pessoa.Pessoa;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
@Entity @Table(name="dividas")
public class Divida extends BaseEntity {
    @Column(nullable=false,length=200) private String descricao;
    @Column(nullable=false,length=30) private String tipo; // BANCARIA,FINANCIAMENTO,LOJA,PESSOAL,FAMILIAR,TERCEIROS,OUTRO
    @Column(nullable=false,length=20) private String natureza; // PAGAR, RECEBER
    @Column(nullable=false,length=120) private String credor;
    @Column(nullable=false,length=120) private String devedor;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="pessoa_relacionada_id") private Pessoa pessoaRelacionada;
    @Column(name="valor_original",nullable=false,precision=19,scale=2) private BigDecimal valorOriginal;
    @Column(name="saldo_pendente",nullable=false,precision=19,scale=2) private BigDecimal saldoPendente;
    @Column(name="taxa_juros_mensal",precision=7,scale=4) private BigDecimal taxaJurosMensal;
    @Column(name="quantidade_parcelas") private Integer quantidadeParcelas;
    @Column(name="data_inicio",nullable=false) private LocalDate dataInicio;
    @Column(nullable=false,length=20) private String status; // ABERTA,QUITADA,ATRASADA,CANCELADA
    @Column(columnDefinition="TEXT") private String observacoes;
    public String getDescricao(){return descricao;} public void setDescricao(String descricao){this.descricao=descricao;}
    public String getTipo(){return tipo;} public void setTipo(String tipo){this.tipo=tipo;}
    public String getNatureza(){return natureza;} public void setNatureza(String natureza){this.natureza=natureza;}
    public String getCredor(){return credor;} public void setCredor(String credor){this.credor=credor;}
    public String getDevedor(){return devedor;} public void setDevedor(String devedor){this.devedor=devedor;}
    public Pessoa getPessoaRelacionada(){return pessoaRelacionada;} public void setPessoaRelacionada(Pessoa pessoaRelacionada){this.pessoaRelacionada=pessoaRelacionada;}
    public BigDecimal getValorOriginal(){return valorOriginal;} public void setValorOriginal(BigDecimal valorOriginal){this.valorOriginal=valorOriginal;}
    public BigDecimal getSaldoPendente(){return saldoPendente;} public void setSaldoPendente(BigDecimal saldoPendente){this.saldoPendente=saldoPendente;}
    public BigDecimal getTaxaJurosMensal(){return taxaJurosMensal;} public void setTaxaJurosMensal(BigDecimal taxaJurosMensal){this.taxaJurosMensal=taxaJurosMensal;}
    public Integer getQuantidadeParcelas(){return quantidadeParcelas;} public void setQuantidadeParcelas(Integer quantidadeParcelas){this.quantidadeParcelas=quantidadeParcelas;}
    public LocalDate getDataInicio(){return dataInicio;} public void setDataInicio(LocalDate dataInicio){this.dataInicio=dataInicio;}
    public String getStatus(){return status;} public void setStatus(String status){this.status=status;}
    public String getObservacoes(){return observacoes;} public void setObservacoes(String observacoes){this.observacoes=observacoes;}
}
