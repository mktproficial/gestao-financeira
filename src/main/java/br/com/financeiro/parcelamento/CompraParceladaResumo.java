package br.com.financeiro.parcelamento;

import java.math.BigDecimal;
import java.time.LocalDate;

public class CompraParceladaResumo {
    public final String id;
    public final String descricao;
    public final BigDecimal valorTotal;
    public final int quantidadeParcelas;
    public final String pessoaNome;
    public final LocalDate dataCompra;
    public CompraParceladaResumo(String id, String descricao, BigDecimal valorTotal, int quantidadeParcelas, String pessoaNome, LocalDate dataCompra) {
        this.id=id; this.descricao=descricao; this.valorTotal=valorTotal; this.quantidadeParcelas=quantidadeParcelas; this.pessoaNome=pessoaNome; this.dataCompra=dataCompra;
    }
}
