package br.com.financeiro.reserva;

import java.math.BigDecimal;
import java.time.LocalDate;

public class MovimentacaoReservaResumo {
    public final LocalDate data;
    public final String tipo;
    public final BigDecimal valor;
    public final String contaNome;
    public final String observacao;
    public MovimentacaoReservaResumo(LocalDate data, String tipo, BigDecimal valor, String contaNome, String observacao) {
        this.data=data; this.tipo=tipo; this.valor=valor; this.contaNome=contaNome; this.observacao=observacao;
    }
}
