package br.com.financeiro.conta;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.math.BigDecimal;
import java.util.List;

public interface TransferenciaRepository extends JpaRepository<Transferencia, String> {

    @Query("select distinct t from Transferencia t join fetch t.contaOrigem join fetch t.contaDestino " +
            "order by t.dataTransferencia desc, t.createdAt desc")
    List<Transferencia> findAllComContas();

    @Query("select distinct t from Transferencia t join fetch t.contaOrigem join fetch t.contaDestino " +
            "where t.contaOrigem.id = :contaId or t.contaDestino.id = :contaId order by t.dataTransferencia desc, t.createdAt desc")
    List<Transferencia> findByContaComContas(String contaId);

    List<Transferencia> findByContaOrigemIdOrContaDestinoIdOrderByDataTransferenciaDesc(String origemId, String destinoId);

    @Query("select coalesce(sum(t.valor),0) from Transferencia t where t.contaDestino.id = :contaId and t.status = 'EFETIVADA'")
    BigDecimal somaEntradas(String contaId);

    @Query("select coalesce(sum(t.valor),0) from Transferencia t where t.contaOrigem.id = :contaId and t.status = 'EFETIVADA'")
    BigDecimal somaSaidas(String contaId);
}
