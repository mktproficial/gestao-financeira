package br.com.financeiro.divida;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;
public interface DividaRepository extends JpaRepository<Divida,String> {
    @Query("select d from Divida d left join fetch d.pessoaRelacionada order by d.dataInicio desc")
    List<Divida> findAllComPessoaOrderByDataInicioDesc();
    @Query("select d from Divida d left join fetch d.pessoaRelacionada where d.id = :id")
    Optional<Divida> findByIdComPessoa(String id);
    List<Divida> findAllByOrderByDataInicioDesc();
}
