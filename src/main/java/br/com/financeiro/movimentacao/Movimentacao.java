package br.com.financeiro.movimentacao;
import br.com.financeiro.categoria.Categoria;
import br.com.financeiro.common.BaseEntity;
import br.com.financeiro.common.StatusMovimentacao;
import br.com.financeiro.common.TipoMovimentacao;
import br.com.financeiro.conta.ContaFinanceira;
import br.com.financeiro.familia.GrupoFamiliar;
import br.com.financeiro.pessoa.Pessoa;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "movimentacoes")
public class Movimentacao extends BaseEntity {
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=20)
    private TipoMovimentacao tipo;
    @Column(nullable=false, length=200)
    private String descricao;
    @Column(nullable=false, precision=19, scale=2)
    private BigDecimal valor;
    @Column(name="data_competencia", nullable=false)
    private LocalDate dataCompetencia;
    @Column(name="data_caixa")
    private LocalDate dataCaixa;
    @Column(name="data_pagamento_recebimento")
    private LocalDate dataPagamentoRecebimento;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="categoria_id")
    private Categoria categoria;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="subcategoria_id")
    private Categoria subcategoria;
    @ManyToOne(optional=false, fetch=FetchType.LAZY) @JoinColumn(name="pessoa_id")
    private Pessoa pessoa;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="conta_id")
    private ContaFinanceira conta;
    @Column(name="cartao_id", length=36)
    private String cartaoId;
    @Column(name="fatura_id", length=36)
    private String faturaId;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="grupo_id")
    private GrupoFamiliar grupo;
    @Column(name="forma_pagamento", length=40)
    private String formaPagamento;
    @Column(columnDefinition="TEXT")
    private String observacoes;
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=20)
    private StatusMovimentacao status = StatusMovimentacao.EFETIVADA;
    @Column(name="recorrencia_lancamento_id", length=36)
    private String recorrenciaLancamentoId;
    @Column(name="compra_parcelada_id", length=36)
    private String compraParceladaId;
    @Column(name="parcela_id", length=36)
    private String parcelaId;
    @Column(name="referencia_tipo", length=40)
    private String referenciaTipo; // NORMAL, PARCELA_CARTAO, PAGAMENTO_FATURA, PARCELA_DIRETA

    public TipoMovimentacao getTipo(){return tipo;} public void setTipo(TipoMovimentacao tipo){this.tipo=tipo;}
    public String getDescricao(){return descricao;} public void setDescricao(String descricao){this.descricao=descricao;}
    public BigDecimal getValor(){return valor;} public void setValor(BigDecimal valor){this.valor=valor;}
    public LocalDate getDataCompetencia(){return dataCompetencia;} public void setDataCompetencia(LocalDate dataCompetencia){this.dataCompetencia=dataCompetencia;}
    public LocalDate getDataCaixa(){return dataCaixa;} public void setDataCaixa(LocalDate dataCaixa){this.dataCaixa=dataCaixa;}
    public LocalDate getDataPagamentoRecebimento(){return dataPagamentoRecebimento;} public void setDataPagamentoRecebimento(LocalDate dataPagamentoRecebimento){this.dataPagamentoRecebimento=dataPagamentoRecebimento;}
    public Categoria getCategoria(){return categoria;} public void setCategoria(Categoria categoria){this.categoria=categoria;}
    public Categoria getSubcategoria(){return subcategoria;} public void setSubcategoria(Categoria subcategoria){this.subcategoria=subcategoria;}
    public Pessoa getPessoa(){return pessoa;} public void setPessoa(Pessoa pessoa){this.pessoa=pessoa;}
    public ContaFinanceira getConta(){return conta;} public void setConta(ContaFinanceira conta){this.conta=conta;}
    public String getCartaoId(){return cartaoId;} public void setCartaoId(String cartaoId){this.cartaoId=cartaoId;}
    public String getFaturaId(){return faturaId;} public void setFaturaId(String faturaId){this.faturaId=faturaId;}
    public GrupoFamiliar getGrupo(){return grupo;} public void setGrupo(GrupoFamiliar grupo){this.grupo=grupo;}
    public String getFormaPagamento(){return formaPagamento;} public void setFormaPagamento(String formaPagamento){this.formaPagamento=formaPagamento;}
    public String getObservacoes(){return observacoes;} public void setObservacoes(String observacoes){this.observacoes=observacoes;}
    public StatusMovimentacao getStatus(){return status;} public void setStatus(StatusMovimentacao status){this.status=status;}
    public String getRecorrenciaLancamentoId(){return recorrenciaLancamentoId;} public void setRecorrenciaLancamentoId(String recorrenciaLancamentoId){this.recorrenciaLancamentoId=recorrenciaLancamentoId;}
    public String getCompraParceladaId(){return compraParceladaId;} public void setCompraParceladaId(String compraParceladaId){this.compraParceladaId=compraParceladaId;}
    public String getParcelaId(){return parcelaId;} public void setParcelaId(String parcelaId){this.parcelaId=parcelaId;}
    public String getReferenciaTipo(){return referenciaTipo;} public void setReferenciaTipo(String referenciaTipo){this.referenciaTipo=referenciaTipo;}
}
