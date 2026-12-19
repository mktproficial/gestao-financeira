package br.com.financeiro.parcelamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
public interface CompraParceladaRepository extends JpaRepository<CompraParcelada,String> {
    @Query("select c from CompraParcelada c join fetch c.pessoa order by c.dataCompra desc, c.createdAt desc")
    List<CompraParcelada> findAllComPessoa();
    List<CompraParcelada> findAllByOrderByDataCompraDesc();
    List<CompraParcelada> findByPessoaIdOrderByDataCompraDesc(String pessoaId);
}
