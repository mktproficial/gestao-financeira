package br.com.financeiro.reserva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.math.BigDecimal;
import java.util.List;
public interface MovimentacaoReservaRepository extends JpaRepository<MovimentacaoReserva, String> {
    @Query("select m from MovimentacaoReserva m join fetch m.conta where m.reserva.id = :reservaId order by m.data desc, m.createdAt desc")
    List<MovimentacaoReserva> findDetalhadaByReservaId(String reservaId);
    List<MovimentacaoReserva> findByReservaIdOrderByDataDesc(String reservaId);
    @Query("select coalesce(sum(m.valor),0) from MovimentacaoReserva m where m.conta.id = :contaId and m.tipo = 'DEPOSITO'")
    BigDecimal somaDepositosPorConta(String contaId);
    @Query("select coalesce(sum(m.valor),0) from MovimentacaoReserva m where m.conta.id = :contaId and m.tipo = 'RETIRADA'")
    BigDecimal somaRetiradasPorConta(String contaId);
}
