package br.com.financeiro.parcelamento;
import br.com.financeiro.common.BaseEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
@Entity @Table(name="parcelas")
public class Parcela extends BaseEntity {
    @ManyToOne(optional=false,fetch=FetchType.LAZY) @JoinColumn(name="compra_parcelada_id") private CompraParcelada compraParcelada;
    @Column(name="numero_parcela",nullable=false) private int numeroParcela;
    @Column(nullable=false,precision=19,scale=2) private BigDecimal valor;
    @Column(name="data_vencimento",nullable=false) private LocalDate dataVencimento;
    @Column(name="data_pagamento") private LocalDate dataPagamento;
    @Column(nullable=false,length=20) private String status; // PENDENTE,PAGA,VENCIDA,ANTECIPADA,CANCELADA
    @Column(name="fatura_id",length=36) private String faturaId;
    @Column(name="movimentacao_id",length=36) private String movimentacaoId;
    public CompraParcelada getCompraParcelada(){return compraParcelada;} public void setCompraParcelada(CompraParcelada compraParcelada){this.compraParcelada=compraParcelada;}
    public int getNumeroParcela(){return numeroParcela;} public void setNumeroParcela(int numeroParcela){this.numeroParcela=numeroParcela;}
    public BigDecimal getValor(){return valor;} public void setValor(BigDecimal valor){this.valor=valor;}
    public LocalDate getDataVencimento(){return dataVencimento;} public void setDataVencimento(LocalDate dataVencimento){this.dataVencimento=dataVencimento;}
    public LocalDate getDataPagamento(){return dataPagamento;} public void setDataPagamento(LocalDate dataPagamento){this.dataPagamento=dataPagamento;}
    public String getStatus(){return status;} public void setStatus(String status){this.status=status;}
    public String getFaturaId(){return faturaId;} public void setFaturaId(String faturaId){this.faturaId=faturaId;}
    public String getMovimentacaoId(){return movimentacaoId;} public void setMovimentacaoId(String movimentacaoId){this.movimentacaoId=movimentacaoId;}
}
