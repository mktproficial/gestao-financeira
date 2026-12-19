package br.com.financeiro.cartao;
import br.com.financeiro.common.BaseEntity;
import br.com.financeiro.conta.ContaFinanceira;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
@Entity @Table(name="pagamentos_fatura")
public class PagamentoFatura extends BaseEntity {
    @ManyToOne(optional=false, fetch=FetchType.LAZY) @JoinColumn(name="fatura_id") private FaturaCartao fatura;
    @ManyToOne(optional=false, fetch=FetchType.LAZY) @JoinColumn(name="conta_id") private ContaFinanceira conta;
    @Column(name="data_pagamento", nullable=false) private LocalDate dataPagamento;
    @Column(nullable=false, precision=19,scale=2) private BigDecimal valor;
    @Column(columnDefinition="TEXT") private String observacao;
    public FaturaCartao getFatura(){return fatura;} public void setFatura(FaturaCartao fatura){this.fatura=fatura;}
    public ContaFinanceira getConta(){return conta;} public void setConta(ContaFinanceira conta){this.conta=conta;}
    public LocalDate getDataPagamento(){return dataPagamento;} public void setDataPagamento(LocalDate dataPagamento){this.dataPagamento=dataPagamento;}
    public BigDecimal getValor(){return valor;} public void setValor(BigDecimal valor){this.valor=valor;}
    public String getObservacao(){return observacao;} public void setObservacao(String observacao){this.observacao=observacao;}
}
