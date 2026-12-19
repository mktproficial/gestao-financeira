package br.com.financeiro.reserva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
public interface ReservaFinanceiraRepository extends JpaRepository<ReservaFinanceira,String> {
    @Query("select r from ReservaFinanceira r left join fetch r.pessoa left join fetch r.grupo order by r.nome asc")
    List<ReservaFinanceira> findAllComProprietario();
    @Query("select r from ReservaFinanceira r left join fetch r.pessoa left join fetch r.grupo where r.ativa = true order by r.nome asc")
    List<ReservaFinanceira> findAtivasComProprietario();
    List<ReservaFinanceira> findAllByOrderByNomeAsc();
    List<ReservaFinanceira> findByPessoaIdOrderByNomeAsc(String pessoaId);
    List<ReservaFinanceira> findByGrupoIdOrderByNomeAsc(String grupoId);
}
