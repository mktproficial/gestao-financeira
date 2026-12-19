package br.com.financeiro.recorrencia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;
public interface LancamentoRecorrenteRepository extends JpaRepository<LancamentoRecorrente,String> {
    Optional<LancamentoRecorrente> findByContaRecorrenteIdAndCompetencia(String contaRecorrenteId, String competencia);
    List<LancamentoRecorrente> findByContaRecorrenteIdOrderByDataPrevistaDesc(String contaRecorrenteId);
    List<LancamentoRecorrente> findByStatusOrderByDataPrevistaAsc(String status);

    @Query("select l from LancamentoRecorrente l join fetch l.contaRecorrente where l.status = 'PENDENTE' order by l.dataPrevista asc")
    List<LancamentoRecorrente> findPendentesComConta();
}
