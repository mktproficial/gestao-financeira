package br.com.financeiro.divida;
import br.com.financeiro.common.BaseEntity;
import br.com.financeiro.conta.ContaFinanceira;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
@Entity @Table(name="pagamentos_divida")
public class PagamentoDivida extends BaseEntity {
    @ManyToOne(optional=false,fetch=FetchType.LAZY) @JoinColumn(name="divida_id") private Divida divida;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="parcela_divida_id") private ParcelaDivida parcelaDivida;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="conta_id") private ContaFinanceira conta;
    @Column(name="data_pagamento",nullable=false) private LocalDate dataPagamento;
    @Column(name="valor_principal",nullable=false,precision=19,scale=2) private BigDecimal valorPrincipal = BigDecimal.ZERO;
    @Column(name="valor_juros",nullable=false,precision=19,scale=2) private BigDecimal valorJuros = BigDecimal.ZERO;
    @Column(name="valor_multa",nullable=false,precision=19,scale=2) private BigDecimal valorMulta = BigDecimal.ZERO;
    @Column(name="valor_desconto",nullable=false,precision=19,scale=2) private BigDecimal valorDesconto = BigDecimal.ZERO;
    @Column(name="valor_total",nullable=false,precision=19,scale=2) private BigDecimal valorTotal;
    @Column(columnDefinition="TEXT") private String observacao;
    public Divida getDivida(){return divida;} public void setDivida(Divida divida){this.divida=divida;}
    public ParcelaDivida getParcelaDivida(){return parcelaDivida;} public void setParcelaDivida(ParcelaDivida parcelaDivida){this.parcelaDivida=parcelaDivida;}
    public ContaFinanceira getConta(){return conta;} public void setConta(ContaFinanceira conta){this.conta=conta;}
    public LocalDate getDataPagamento(){return dataPagamento;} public void setDataPagamento(LocalDate dataPagamento){this.dataPagamento=dataPagamento;}
    public BigDecimal getValorPrincipal(){return valorPrincipal;} public void setValorPrincipal(BigDecimal valorPrincipal){this.valorPrincipal=valorPrincipal;}
    public BigDecimal getValorJuros(){return valorJuros;} public void setValorJuros(BigDecimal valorJuros){this.valorJuros=valorJuros;}
    public BigDecimal getValorMulta(){return valorMulta;} public void setValorMulta(BigDecimal valorMulta){this.valorMulta=valorMulta;}
    public BigDecimal getValorDesconto(){return valorDesconto;} public void setValorDesconto(BigDecimal valorDesconto){this.valorDesconto=valorDesconto;}
    public BigDecimal getValorTotal(){return valorTotal;} public void setValorTotal(BigDecimal valorTotal){this.valorTotal=valorTotal;}
    public String getObservacao(){return observacao;} public void setObservacao(String observacao){this.observacao=observacao;}
}
