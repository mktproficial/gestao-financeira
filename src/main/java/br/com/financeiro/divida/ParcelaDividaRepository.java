package br.com.financeiro.divida;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ParcelaDividaRepository extends JpaRepository<ParcelaDivida,String> {
    List<ParcelaDivida> findByDividaIdOrderByNumeroParcelaAsc(String dividaId);
}
