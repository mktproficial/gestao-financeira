package br.com.financeiro.orcamento;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface OrcamentoCategoriaRepository extends JpaRepository<OrcamentoCategoria, String> {

    @Query("select o from OrcamentoCategoria o join fetch o.categoria where o.competenciaAno = :ano and o.competenciaMes = :mes")
    List<OrcamentoCategoria> findByCompetenciaComCategoria(int ano, int mes);

    @Query("select o from OrcamentoCategoria o join fetch o.categoria where o.categoria.id = :categoriaId and o.competenciaAno = :ano and o.competenciaMes = :mes")
    Optional<OrcamentoCategoria> findByCategoriaIdAndCompetencia(String categoriaId, int ano, int mes);
}
