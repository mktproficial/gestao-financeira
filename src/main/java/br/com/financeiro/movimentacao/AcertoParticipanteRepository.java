package br.com.financeiro.movimentacao;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface AcertoParticipanteRepository extends JpaRepository<AcertoParticipante, String> {
    List<AcertoParticipante> findByMovimentacaoId(String movimentacaoId);
}
