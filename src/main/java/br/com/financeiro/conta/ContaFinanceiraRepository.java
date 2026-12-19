package br.com.financeiro.conta;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ContaFinanceiraRepository extends JpaRepository<ContaFinanceira, String> {
    List<ContaFinanceira> findAllByOrderByNomeAsc();
    List<ContaFinanceira> findByAtivaTrueOrderByNomeAsc();
    List<ContaFinanceira> findByPessoaIdOrderByNomeAsc(String pessoaId);
    List<ContaFinanceira> findByGrupoIdOrderByNomeAsc(String grupoId);
}
