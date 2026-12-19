package br.com.financeiro.movimentacao;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ParticipacaoDespesaRepository extends JpaRepository<ParticipacaoDespesa, String> {
    List<ParticipacaoDespesa> findByMovimentacaoId(String movimentacaoId);
    List<ParticipacaoDespesa> findByPessoaId(String pessoaId);
}
