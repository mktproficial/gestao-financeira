package br.com.financeiro.movimentacao;

import java.math.BigDecimal;

public class ParticipacaoResumo {
    public final String pessoaNome;
    public final BigDecimal valorResponsabilidade;
    public final BigDecimal valorPago;
    public ParticipacaoResumo(String pessoaNome, BigDecimal valorResponsabilidade, BigDecimal valorPago) {
        this.pessoaNome = pessoaNome; this.valorResponsabilidade = valorResponsabilidade; this.valorPago = valorPago;
    }
}
