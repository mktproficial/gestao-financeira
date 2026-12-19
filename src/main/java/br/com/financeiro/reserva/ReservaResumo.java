package br.com.financeiro.reserva;

import java.math.BigDecimal;

public class ReservaResumo {
    public final String id;
    public final String nome;
    public final String nomeDono;
    public final BigDecimal saldo;
    public final BigDecimal objetivoValor;
    public final boolean ativa;
    public ReservaResumo(String id, String nome, String nomeDono, BigDecimal saldo, BigDecimal objetivoValor, boolean ativa) {
        this.id=id; this.nome=nome; this.nomeDono=nomeDono; this.saldo=saldo; this.objetivoValor=objetivoValor; this.ativa=ativa;
    }
}
