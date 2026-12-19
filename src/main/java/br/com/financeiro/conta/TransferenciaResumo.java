package br.com.financeiro.conta;

import java.math.BigDecimal;
import java.time.LocalDate;

public class TransferenciaResumo {
    private final String id;
    private final LocalDate dataTransferencia;
    private final String contaOrigemNome;
    private final String contaDestinoNome;
    private final BigDecimal valor;
    private final String observacao;
    private final String status;

    public TransferenciaResumo(String id, LocalDate dataTransferencia, String contaOrigemNome, String contaDestinoNome,
                               BigDecimal valor, String observacao, String status) {
        this.id = id;
        this.dataTransferencia = dataTransferencia;
        this.contaOrigemNome = contaOrigemNome;
        this.contaDestinoNome = contaDestinoNome;
        this.valor = valor;
        this.observacao = observacao;
        this.status = status;
    }

    public String getId() { return id; }
    public LocalDate getDataTransferencia() { return dataTransferencia; }
    public String getContaOrigemNome() { return contaOrigemNome; }
    public String getContaDestinoNome() { return contaDestinoNome; }
    public BigDecimal getValor() { return valor; }
    public String getObservacao() { return observacao; }
    public String getStatus() { return status; }
}