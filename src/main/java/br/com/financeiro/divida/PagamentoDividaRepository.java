package br.com.financeiro.divida;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface PagamentoDividaRepository extends JpaRepository<PagamentoDivida,String> {
    List<PagamentoDivida> findByDividaIdOrderByDataPagamentoDesc(String dividaId);
}
