package br.com.financeiro.divida;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
public interface PagamentoDividaRepository extends JpaRepository<PagamentoDivida,String> {
    @Query("select p from PagamentoDivida p left join fetch p.parcelaDivida left join fetch p.conta where p.divida.id = :dividaId order by p.dataPagamento desc")
    List<PagamentoDivida> findByDividaIdComDetalhes(String dividaId);
    List<PagamentoDivida> findByDividaIdOrderByDataPagamentoDesc(String dividaId);
}
