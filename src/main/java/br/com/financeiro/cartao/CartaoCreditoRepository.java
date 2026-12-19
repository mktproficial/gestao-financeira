package br.com.financeiro.cartao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
public interface CartaoCreditoRepository extends JpaRepository<CartaoCredito,String> {
    @Query("select c from CartaoCredito c join fetch c.titular order by c.nome asc")
    List<CartaoCredito> findAllComTitular();
    List<CartaoCredito> findAllByOrderByNomeAsc();
    List<CartaoCredito> findByTitularIdOrderByNomeAsc(String pessoaId);
}
