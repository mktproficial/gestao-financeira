package br.com.financeiro.reserva;
import br.com.financeiro.common.BaseEntity;
import br.com.financeiro.familia.GrupoFamiliar;
import br.com.financeiro.pessoa.Pessoa;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name="reservas_financeiras")
public class ReservaFinanceira extends BaseEntity {
    @Column(nullable=false,length=120) private String nome;
    @Column(columnDefinition="TEXT") private String descricao;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="pessoa_id") private Pessoa pessoa;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="grupo_id") private GrupoFamiliar grupo;
    @Column(name="objetivo_valor", precision=19, scale=2) private BigDecimal objetivoValor;
    @Column(nullable=false, precision=19, scale=2) private BigDecimal saldo = BigDecimal.ZERO;
    @Column(nullable=false) private boolean ativa = true;
    public String getNome(){return nome;} public void setNome(String nome){this.nome=nome;}
    public String getDescricao(){return descricao;} public void setDescricao(String descricao){this.descricao=descricao;}
    public Pessoa getPessoa(){return pessoa;} public void setPessoa(Pessoa pessoa){this.pessoa=pessoa;}
    public GrupoFamiliar getGrupo(){return grupo;} public void setGrupo(GrupoFamiliar grupo){this.grupo=grupo;}
    public BigDecimal getObjetivoValor(){return objetivoValor;} public void setObjetivoValor(BigDecimal objetivoValor){this.objetivoValor=objetivoValor;}
    public BigDecimal getSaldo(){return saldo;} public void setSaldo(BigDecimal saldo){this.saldo=saldo;}
    public boolean isAtiva(){return ativa;} public void setAtiva(boolean ativa){this.ativa=ativa;}
    public String getNomeDono(){ return pessoa!=null ? pessoa.getNome() : (grupo!=null?grupo.getNome():"-"); }
}
