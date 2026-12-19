package br.com.financeiro.movimentacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
public interface ParticipacaoDespesaRepository extends JpaRepository<ParticipacaoDespesa, String> {
    @Query("select p from ParticipacaoDespesa p join fetch p.pessoa where p.movimentacao.id = :movimentacaoId order by p.pessoa.nome")
    List<ParticipacaoDespesa> findDetalhadaByMovimentacaoId(String movimentacaoId);
    List<ParticipacaoDespesa> findByMovimentacaoId(String movimentacaoId);
    List<ParticipacaoDespesa> findByPessoaId(String pessoaId);
}
