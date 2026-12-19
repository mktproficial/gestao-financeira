package br.com.financeiro.recorrencia;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ContaRecorrenteRepository extends JpaRepository<ContaRecorrente,String> {
    List<ContaRecorrente> findAllByOrderByNomeAsc();
    List<ContaRecorrente> findByAtivaTrueOrderByNomeAsc();
}
