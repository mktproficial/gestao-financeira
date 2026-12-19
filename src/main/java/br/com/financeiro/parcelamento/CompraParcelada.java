package br.com.financeiro.parcelamento;
import br.com.financeiro.common.BaseEntity;
import br.com.financeiro.conta.ContaFinanceira;
import br.com.financeiro.familia.GrupoFamiliar;
import br.com.financeiro.pessoa.Pessoa;
import br.com.financeiro.categoria.Categoria;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
@Entity @Table(name="compras_parceladas")
public class CompraParcelada extends BaseEntity {
    @Column(nullable=false,length=200) private String descricao;
    @Column(name="valor_total",nullable=false,precision=19,scale=2) private BigDecimal valorTotal;
    @Column(name="quantidade_parcelas",nullable=false) private int quantidadeParcelas;
    @Column(name="data_compra",nullable=false) private LocalDate dataCompra;
    @Column(name="primeira_competencia",nullable=false) private LocalDate primeiraCompetencia;
    @ManyToOne(optional=false,fetch=FetchType.LAZY) @JoinColumn(name="pessoa_id") private Pessoa pessoa;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="conta_id") private ContaFinanceira conta;
    @Column(name="cartao_id", length=36) private String cartaoId;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="categoria_id") private Categoria categoria;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="grupo_id") private GrupoFamiliar grupo;
    public String getDescricao(){return descricao;} public void setDescricao(String descricao){this.descricao=descricao;}
    public BigDecimal getValorTotal(){return valorTotal;} public void setValorTotal(BigDecimal valorTotal){this.valorTotal=valorTotal;}
    public int getQuantidadeParcelas(){return quantidadeParcelas;} public void setQuantidadeParcelas(int quantidadeParcelas){this.quantidadeParcelas=quantidadeParcelas;}
    public LocalDate getDataCompra(){return dataCompra;} public void setDataCompra(LocalDate dataCompra){this.dataCompra=dataCompra;}
    public LocalDate getPrimeiraCompetencia(){return primeiraCompetencia;} public void setPrimeiraCompetencia(LocalDate primeiraCompetencia){this.primeiraCompetencia=primeiraCompetencia;}
    public Pessoa getPessoa(){return pessoa;} public void setPessoa(Pessoa pessoa){this.pessoa=pessoa;}
    public ContaFinanceira getConta(){return conta;} public void setConta(ContaFinanceira conta){this.conta=conta;}
    public String getCartaoId(){return cartaoId;} public void setCartaoId(String cartaoId){this.cartaoId=cartaoId;}
    public Categoria getCategoria(){return categoria;} public void setCategoria(Categoria categoria){this.categoria=categoria;}
    public GrupoFamiliar getGrupo(){return grupo;} public void setGrupo(GrupoFamiliar grupo){this.grupo=grupo;}
}
