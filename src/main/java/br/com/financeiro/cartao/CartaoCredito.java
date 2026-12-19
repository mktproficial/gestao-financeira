package br.com.financeiro.cartao;
import br.com.financeiro.common.BaseEntity;
import br.com.financeiro.pessoa.Pessoa;
import jakarta.persistence.*;
import java.math.BigDecimal;
@Entity @Table(name="cartoes_credito")
public class CartaoCredito extends BaseEntity {
    @Column(nullable=false,length=120) private String nome;
    @Column(length=120) private String instituicao;
    @ManyToOne(optional=false, fetch=FetchType.LAZY) @JoinColumn(name="titular_pessoa_id") private Pessoa titular;
    @Column(name="limite_total", nullable=false, precision=19,scale=2) private BigDecimal limiteTotal;
    @Column(name="dia_fechamento", nullable=false) private int diaFechamento;
    @Column(name="dia_vencimento", nullable=false) private int diaVencimento;
    @Column(nullable=false) private boolean ativo = true;
    public String getNome(){return nome;} public void setNome(String nome){this.nome=nome;}
    public String getInstituicao(){return instituicao;} public void setInstituicao(String instituicao){this.instituicao=instituicao;}
    public Pessoa getTitular(){return titular;} public void setTitular(Pessoa titular){this.titular=titular;}
    public BigDecimal getLimiteTotal(){return limiteTotal;} public void setLimiteTotal(BigDecimal limiteTotal){this.limiteTotal=limiteTotal;}
    public int getDiaFechamento(){return diaFechamento;} public void setDiaFechamento(int diaFechamento){this.diaFechamento=diaFechamento;}
    public int getDiaVencimento(){return diaVencimento;} public void setDiaVencimento(int diaVencimento){this.diaVencimento=diaVencimento;}
    public boolean isAtivo(){return ativo;} public void setAtivo(boolean ativo){this.ativo=ativo;}
}
