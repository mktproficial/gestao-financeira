package br.com.financeiro.conta;
import br.com.financeiro.common.BaseEntity;
import br.com.financeiro.familia.GrupoFamiliar;
import br.com.financeiro.pessoa.Pessoa;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "contas_financeiras")
public class ContaFinanceira extends BaseEntity {
    @Column(nullable=false, length=120)
    private String nome;
    @Column(nullable=false, length=40)
    private String tipo; // CORRENTE, POUPANCA, DIGITAL, DINHEIRO, TRADICIONAL, OUTRA
    @Column(length=120)
    private String instituicao;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="pessoa_id")
    private Pessoa pessoa;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="grupo_id")
    private GrupoFamiliar grupo;
    @Column(name="saldo_inicial", nullable=false, precision=19, scale=2)
    private BigDecimal saldoInicial = BigDecimal.ZERO;
    @Column(name="data_referencia_saldo", nullable=false)
    private LocalDate dataReferenciaSaldo;
    @Column(name="permite_saldo_negativo", nullable=false)
    private boolean permiteSaldoNegativo = false;
    @Column(nullable=false)
    private boolean ativa = true;

    public String getNome(){return nome;} public void setNome(String nome){this.nome=nome;}
    public String getTipo(){return tipo;} public void setTipo(String tipo){this.tipo=tipo;}
    public String getInstituicao(){return instituicao;} public void setInstituicao(String instituicao){this.instituicao=instituicao;}
    public Pessoa getPessoa(){return pessoa;} public void setPessoa(Pessoa pessoa){this.pessoa=pessoa;}
    public GrupoFamiliar getGrupo(){return grupo;} public void setGrupo(GrupoFamiliar grupo){this.grupo=grupo;}
    public BigDecimal getSaldoInicial(){return saldoInicial;} public void setSaldoInicial(BigDecimal saldoInicial){this.saldoInicial=saldoInicial;}
    public LocalDate getDataReferenciaSaldo(){return dataReferenciaSaldo;} public void setDataReferenciaSaldo(LocalDate dataReferenciaSaldo){this.dataReferenciaSaldo=dataReferenciaSaldo;}
    public boolean isPermiteSaldoNegativo(){return permiteSaldoNegativo;} public void setPermiteSaldoNegativo(boolean permiteSaldoNegativo){this.permiteSaldoNegativo=permiteSaldoNegativo;}
    public boolean isAtiva(){return ativa;} public void setAtiva(boolean ativa){this.ativa=ativa;}
    public String getNomeDono(){ return pessoa!=null ? pessoa.getNome() : (grupo!=null ? grupo.getNome() : "-"); }
}
