package br.com.financeiro.recorrencia;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface LancamentoRecorrenteRepository extends JpaRepository<LancamentoRecorrente,String> {
    Optional<LancamentoRecorrente> findByContaRecorrenteIdAndCompetencia(String contaRecorrenteId, String competencia);
    List<LancamentoRecorrente> findByContaRecorrenteIdOrderByDataPrevistaDesc(String contaRecorrenteId);
    List<LancamentoRecorrente> findByStatusOrderByDataPrevistaAsc(String status);
}
