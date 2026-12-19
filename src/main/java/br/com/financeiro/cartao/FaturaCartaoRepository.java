package br.com.financeiro.cartao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;
public interface FaturaCartaoRepository extends JpaRepository<FaturaCartao,String> {
    List<FaturaCartao> findByCartaoIdOrderByCompetenciaAnoDescCompetenciaMesDesc(String cartaoId);
    Optional<FaturaCartao> findByCartaoIdAndCompetenciaAnoAndCompetenciaMes(String cartaoId, int ano, int mes);
    @Query("select f from FaturaCartao f where f.cartao.id = :cartaoId and f.status in ('ABERTA','FECHADA','PARCIAL') order by f.competenciaAno, f.competenciaMes")
    List<FaturaCartao> findAbertas(String cartaoId);

    @Query("select f from FaturaCartao f join fetch f.cartao c join fetch c.titular where f.status in ('ABERTA','FECHADA','PARCIAL')")
    List<FaturaCartao> findAbertasComCartaoETitular();
}
