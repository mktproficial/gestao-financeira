package br.com.financeiro.api.dto.output;
import java.math.BigDecimal; import java.time.LocalDate;
public record DividaResponse(String id, String descricao, String tipo, String natureza, String credor, String devedor, String pessoaRelacionadaId,
                             BigDecimal valorOriginal, BigDecimal saldoPendente, BigDecimal taxaJurosMensal, Integer quantidadeParcelas,
                             LocalDate dataInicio, String status, String observacoes) {}
