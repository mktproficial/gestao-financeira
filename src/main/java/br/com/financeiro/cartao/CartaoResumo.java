package br.com.financeiro.cartao;

import java.math.BigDecimal;

public class CartaoResumo {
    public final String id;
    public final String nome;
    public final String instituicao;
    public final String titularNome;
    public final BigDecimal limiteTotal;
    public final int diaFechamento;
    public final int diaVencimento;
    public final boolean ativo;
    public CartaoResumo(String id, String nome, String instituicao, String titularNome, BigDecimal limiteTotal, int diaFechamento, int diaVencimento, boolean ativo) {
        this.id=id; this.nome=nome; this.instituicao=instituicao; this.titularNome=titularNome; this.limiteTotal=limiteTotal;
        this.diaFechamento=diaFechamento; this.diaVencimento=diaVencimento; this.ativo=ativo;
    }
}
