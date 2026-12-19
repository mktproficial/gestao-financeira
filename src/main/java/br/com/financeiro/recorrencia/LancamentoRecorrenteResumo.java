package br.com.financeiro.recorrencia;

import java.math.BigDecimal;
import java.time.LocalDate;

public class LancamentoRecorrenteResumo {
    public final String id;
    public final String recorrenciaNome;
    public final String competencia;
    public final LocalDate dataPrevista;
    public final BigDecimal valorPrevisto;
    public final String status;
    public LancamentoRecorrenteResumo(String id, String recorrenciaNome, String competencia, LocalDate dataPrevista, BigDecimal valorPrevisto, String status) {
        this.id=id; this.recorrenciaNome=recorrenciaNome; this.competencia=competencia; this.dataPrevista=dataPrevista; this.valorPrevisto=valorPrevisto; this.status=status;
    }
}
