package br.com.financeiro.recorrencia;
import br.com.financeiro.common.BaseEntity;
import br.com.financeiro.conta.ContaFinanceira;
import br.com.financeiro.categoria.Categoria;
import br.com.financeiro.familia.GrupoFamiliar;
import br.com.financeiro.pessoa.Pessoa;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
@Entity @Table(name="contas_recorrentes")
public class ContaRecorrente extends BaseEntity {
    @Column(nullable=false,length=120) private String nome;
    @Column(nullable=false,length=20) private String tipo; // ENTRADA, DESPESA
    @Column(name="valor_previsto",nullable=false,precision=19,scale=2) private BigDecimal valorPrevisto;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="categoria_id") private Categoria categoria;
    @ManyToOne(optional=false,fetch=FetchType.LAZY) @JoinColumn(name="pessoa_id") private Pessoa pessoa;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="conta_id") private ContaFinanceira conta;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="grupo_id") private GrupoFamiliar grupo;
    @Column(nullable=false,length=20) private String periodicidade;
    @Column(name="intervalo_dias") private Integer intervaloDias;
    @Column(name="dia_vencimento") private Integer diaVencimento;
    @Column(name="data_inicio",nullable=false) private LocalDate dataInicio;
    @Column(name="data_fim") private LocalDate dataFim;
    @Column(nullable=false) private boolean ativa = true;
    public String getNome(){return nome;} public void setNome(String nome){this.nome=nome;}
    public String getTipo(){return tipo;} public void setTipo(String tipo){this.tipo=tipo;}
    public BigDecimal getValorPrevisto(){return valorPrevisto;} public void setValorPrevisto(BigDecimal valorPrevisto){this.valorPrevisto=valorPrevisto;}
    public Categoria getCategoria(){return categoria;} public void setCategoria(Categoria categoria){this.categoria=categoria;}
    public Pessoa getPessoa(){return pessoa;} public void setPessoa(Pessoa pessoa){this.pessoa=pessoa;}
    public ContaFinanceira getConta(){return conta;} public void setConta(ContaFinanceira conta){this.conta=conta;}
    public GrupoFamiliar getGrupo(){return grupo;} public void setGrupo(GrupoFamiliar grupo){this.grupo=grupo;}
    public String getPeriodicidade(){return periodicidade;} public void setPeriodicidade(String periodicidade){this.periodicidade=periodicidade;}
    public Integer getIntervaloDias(){return intervaloDias;} public void setIntervaloDias(Integer intervaloDias){this.intervaloDias=intervaloDias;}
    public Integer getDiaVencimento(){return diaVencimento;} public void setDiaVencimento(Integer diaVencimento){this.diaVencimento=diaVencimento;}
    public LocalDate getDataInicio(){return dataInicio;} public void setDataInicio(LocalDate dataInicio){this.dataInicio=dataInicio;}
    public LocalDate getDataFim(){return dataFim;} public void setDataFim(LocalDate dataFim){this.dataFim=dataFim;}
    public boolean isAtiva(){return ativa;} public void setAtiva(boolean ativa){this.ativa=ativa;}
}
