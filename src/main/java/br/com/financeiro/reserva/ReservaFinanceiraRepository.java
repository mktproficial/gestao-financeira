package br.com.financeiro.reserva;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ReservaFinanceiraRepository extends JpaRepository<ReservaFinanceira,String> {
    List<ReservaFinanceira> findAllByOrderByNomeAsc();
    List<ReservaFinanceira> findByPessoaIdOrderByNomeAsc(String pessoaId);
    List<ReservaFinanceira> findByGrupoIdOrderByNomeAsc(String grupoId);
}
