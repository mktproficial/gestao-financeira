package br.com.financeiro.divida;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface DividaRepository extends JpaRepository<Divida,String> {
    List<Divida> findAllByOrderByDataInicioDesc();
    List<Divida> findByPessoaRelacionadaIdOrderByDataInicioDesc(String pessoaId);
}
