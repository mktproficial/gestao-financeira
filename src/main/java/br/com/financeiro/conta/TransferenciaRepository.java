package br.com.financeiro.conta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.math.BigDecimal;
import java.util.List;

public interface TransferenciaRepository extends JpaRepository<Transferencia, String> {
    List<Transferencia> findByContaOrigemIdOrContaDestinoIdOrderByDataTransferenciaDesc(String origemId, String destinoId);

    @Query("select coalesce(sum(t.valor),0) from Transferencia t where t.contaDestino.id = :contaId and t.status = 'EFETIVADA'")
    BigDecimal somaEntradas(String contaId);

    @Query("select coalesce(sum(t.valor),0) from Transferencia t where t.contaOrigem.id = :contaId and t.status = 'EFETIVADA'")
    BigDecimal somaSaidas(String contaId);
}
