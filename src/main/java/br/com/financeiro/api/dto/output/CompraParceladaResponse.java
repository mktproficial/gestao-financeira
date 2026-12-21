package br.com.financeiro.api.dto.output;
import java.math.BigDecimal; import java.time.LocalDate;
public record CompraParceladaResponse(String id, String descricao, BigDecimal valorTotal, int quantidadeParcelas, String pessoaNome, LocalDate dataCompra, String cartaoId) {}
