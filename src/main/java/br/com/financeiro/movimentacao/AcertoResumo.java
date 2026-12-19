package br.com.financeiro.movimentacao;

import java.math.BigDecimal;
import java.time.LocalDate;

public class AcertoResumo {
    public final String dePessoa;
    public final String paraPessoa;
    public final BigDecimal valor;
    public final LocalDate data;
    public final String observacao;
    public AcertoResumo(String dePessoa, String paraPessoa, BigDecimal valor, LocalDate data, String observacao) {
        this.dePessoa = dePessoa; this.paraPessoa = paraPessoa; this.valor = valor; this.data = data; this.observacao = observacao;
    }
}
