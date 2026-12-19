package br.com.financeiro.conta;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ContaResumo {
    private final String id;
    private final String nome;
    private final String tipo;
    private final String instituicao;
    private final String proprietario;
    private final String proprietarioTipo;
    private final BigDecimal saldoInicial;
    private final BigDecimal saldoAtual;
    private final LocalDate dataReferenciaSaldo;
    private final boolean ativa;
    private final boolean permiteSaldoNegativo;

    public ContaResumo(String id, String nome, String tipo, String instituicao, String proprietario, String proprietarioTipo,
                       BigDecimal saldoInicial, BigDecimal saldoAtual, LocalDate dataReferenciaSaldo, boolean ativa, boolean permiteSaldoNegativo) {
        this.id = id;
        this.nome = nome;
        this.tipo = tipo;
        this.instituicao = instituicao;
        this.proprietario = proprietario;
        this.proprietarioTipo = proprietarioTipo;
        this.saldoInicial = saldoInicial;
        this.saldoAtual = saldoAtual;
        this.dataReferenciaSaldo = dataReferenciaSaldo;
        this.ativa = ativa;
        this.permiteSaldoNegativo = permiteSaldoNegativo;
    }

    public String getId() { return id; }
    public String getNome() { return nome; }
    public String getTipo() { return tipo; }
    public String getInstituicao() { return instituicao; }
    public String getProprietario() { return proprietario; }
    public String getProprietarioTipo() { return proprietarioTipo; }
    public BigDecimal getSaldoInicial() { return saldoInicial; }
    public BigDecimal getSaldoAtual() { return saldoAtual; }
    public LocalDate getDataReferenciaSaldo() { return dataReferenciaSaldo; }
    public boolean isAtiva() { return ativa; }
    public boolean isPermiteSaldoNegativo() { return permiteSaldoNegativo; }
}