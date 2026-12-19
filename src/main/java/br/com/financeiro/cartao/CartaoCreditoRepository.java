package br.com.financeiro.cartao;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface CartaoCreditoRepository extends JpaRepository<CartaoCredito,String> {
    List<CartaoCredito> findAllByOrderByNomeAsc();
    List<CartaoCredito> findByTitularIdOrderByNomeAsc(String pessoaId);
}
