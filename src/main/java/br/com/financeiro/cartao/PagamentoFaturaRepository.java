package br.com.financeiro.cartao;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface PagamentoFaturaRepository extends JpaRepository<PagamentoFatura,String> {
    List<PagamentoFatura> findByFaturaIdOrderByDataPagamentoDesc(String faturaId);
}
