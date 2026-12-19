package br.com.financeiro.movimentacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
public interface AcertoParticipanteRepository extends JpaRepository<AcertoParticipante, String> {
    @Query("select a from AcertoParticipante a join fetch a.dePessoa join fetch a.paraPessoa where a.movimentacao.id = :movimentacaoId order by a.data desc, a.createdAt desc")
    List<AcertoParticipante> findDetalhadaByMovimentacaoId(String movimentacaoId);
    List<AcertoParticipante> findByMovimentacaoId(String movimentacaoId);
}
