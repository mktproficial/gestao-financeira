package br.com.financeiro.reserva;

import java.math.BigDecimal;

public class ReservaResumo {
    public final String id;
    public final String nome;
    public final String descricao;
    public final String nomeDono;
    public final BigDecimal saldo;
    public final BigDecimal objetivoValor;
    public final double percentualAtingido;
    public final boolean ativa;

    public ReservaResumo(String id, String nome, String descricao, String nomeDono,
                         BigDecimal saldo, BigDecimal objetivoValor, double percentualAtingido, boolean ativa) {
        this.id = id;
        this.nome = nome;
        this.descricao = descricao;
        this.nomeDono = nomeDono;
        this.saldo = saldo;
        this.objetivoValor = objetivoValor;
        this.percentualAtingido = percentualAtingido;
        this.ativa = ativa;
    }
}
