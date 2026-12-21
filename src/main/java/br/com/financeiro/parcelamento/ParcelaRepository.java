package br.com.financeiro.parcelamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDate;
import java.util.List;
public interface ParcelaRepository extends JpaRepository<Parcela,String> {
    @Query("select p from Parcela p join fetch p.compraParcelada c where c.id = :compraId order by p.numeroParcela asc")
    List<Parcela> findByCompraParceladaIdComCompra(String compraId);
    List<Parcela> findByCompraParceladaIdOrderByNumeroParcelaAsc(String compraId);
    @Query("select p from Parcela p where p.status = 'PENDENTE' and p.dataVencimento < :hoje")
    List<Parcela> findVencidas(LocalDate hoje);
    @Query("select p from Parcela p where p.status = 'PENDENTE' order by p.dataVencimento asc")
    List<Parcela> findPendentes();

    @Query("select p from Parcela p join fetch p.compraParcelada c left join fetch c.pessoa left join fetch c.grupo where p.status = 'PENDENTE' order by p.dataVencimento asc")
    List<Parcela> findPendentesComCompra();
}
