package br.com.financeiro.movimentacao;

import java.math.BigDecimal;
import java.time.LocalDate;

public class MovimentacaoResumo {
    public final String id;
    public final LocalDate dataCompetencia;
    public final LocalDate dataCaixa;
    public final LocalDate dataPagamentoRecebimento;
    public final String tipo;
    public final String descricao;
    public final BigDecimal valor;
    public final String pessoaId;
    public final String pessoaNome;
    public final String contaId;
    public final String contaNome;
    public final String categoriaId;
    public final String subcategoriaId;
    public final String categoriaNome;
    public final String categoriaCor;
    public final String formaPagamento;
    public final String observacoes;
    public final String status;

    public MovimentacaoResumo(String id, LocalDate dataCompetencia, LocalDate dataCaixa, LocalDate dataPagamentoRecebimento,
                              String tipo, String descricao, BigDecimal valor,
                              String pessoaId, String pessoaNome,
                              String contaId, String contaNome,
                              String categoriaId, String subcategoriaId, String categoriaNome, String categoriaCor,
                              String formaPagamento, String observacoes, String status) {
        this.id = id;
        this.dataCompetencia = dataCompetencia;
        this.dataCaixa = dataCaixa;
        this.dataPagamentoRecebimento = dataPagamentoRecebimento;
        this.tipo = tipo;
        this.descricao = descricao;
        this.valor = valor;
        this.pessoaId = pessoaId;
        this.pessoaNome = pessoaNome;
        this.contaId = contaId;
        this.contaNome = contaNome;
        this.categoriaId = categoriaId;
        this.subcategoriaId = subcategoriaId;
        this.categoriaNome = categoriaNome;
        this.categoriaCor = categoriaCor;
        this.formaPagamento = formaPagamento;
        this.observacoes = observacoes;
        this.status = status;
    }
}
