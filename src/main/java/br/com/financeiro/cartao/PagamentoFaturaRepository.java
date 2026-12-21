package br.com.financeiro.cartao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
public interface PagamentoFaturaRepository extends JpaRepository<PagamentoFatura,String> {
    @Query("select p from PagamentoFatura p join fetch p.fatura join fetch p.conta where p.fatura.id = :faturaId order by p.dataPagamento desc")
    List<PagamentoFatura> findByFaturaIdComDetalhes(String faturaId);
    List<PagamentoFatura> findByFaturaIdOrderByDataPagamentoDesc(String faturaId);
}
