package br.com.financeiro.familia;

import br.com.financeiro.common.BaseEntity;
import br.com.financeiro.pessoa.Pessoa;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "grupo_membros", uniqueConstraints = @UniqueConstraint(name = "uk_gm_grupo_pessoa", columnNames = {"grupo_id","pessoa_id"}))
public class GrupoMembro extends BaseEntity {
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "grupo_id", nullable = false)
    private GrupoFamiliar grupo;
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "pessoa_id", nullable = false)
    private Pessoa pessoa;
    @Column(nullable = false)
    private boolean ativo = true;
    @Column(name = "data_entrada", nullable = false)
    private LocalDate dataEntrada;
    @Column(name = "data_saida")
    private LocalDate dataSaida;

    public GrupoFamiliar getGrupo() { return grupo; }
    public void setGrupo(GrupoFamiliar grupo) { this.grupo = grupo; }
    public Pessoa getPessoa() { return pessoa; }
    public void setPessoa(Pessoa pessoa) { this.pessoa = pessoa; }
    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }
    public LocalDate getDataEntrada() { return dataEntrada; }
    public void setDataEntrada(LocalDate dataEntrada) { this.dataEntrada = dataEntrada; }
    public LocalDate getDataSaida() { return dataSaida; }
    public void setDataSaida(LocalDate dataSaida) { this.dataSaida = dataSaida; }
}
