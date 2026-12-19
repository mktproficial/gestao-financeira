package br.com.financeiro.parcelamento;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface CompraParceladaRepository extends JpaRepository<CompraParcelada,String> {
    List<CompraParcelada> findAllByOrderByDataCompraDesc();
    List<CompraParcelada> findByPessoaIdOrderByDataCompraDesc(String pessoaId);
}
