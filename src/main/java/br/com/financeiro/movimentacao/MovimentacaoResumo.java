package br.com.financeiro.movimentacao;

import java.math.BigDecimal;
import java.time.LocalDate;

public class MovimentacaoResumo {
    public final String id;
    public final LocalDate dataCompetencia;
    public final LocalDate dataCaixa;
    public final String tipo;
    public final String descricao;
    public final BigDecimal valor;
    public final String pessoaNome;
    public final String contaNome;
    public final String categoriaNome;
    public final String status;

    public MovimentacaoResumo(String id, LocalDate dataCompetencia, LocalDate dataCaixa, String tipo, String descricao,
                              BigDecimal valor, String pessoaNome, String contaNome, String categoriaNome, String status) {
        this.id = id; this.dataCompetencia = dataCompetencia; this.dataCaixa = dataCaixa; this.tipo = tipo;
        this.descricao = descricao; this.valor = valor; this.pessoaNome = pessoaNome; this.contaNome = contaNome;
        this.categoriaNome = categoriaNome; this.status = status;
    }
}
