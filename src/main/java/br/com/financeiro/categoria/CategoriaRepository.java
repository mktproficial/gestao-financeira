package br.com.financeiro.categoria;

import br.com.financeiro.common.TipoCategoria;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CategoriaRepository extends JpaRepository<Categoria, String> {
    List<Categoria> findByParentIsNullOrderByTipoAscNomeAsc();
    List<Categoria> findByTipoAndParentIsNullOrderByNomeAsc(TipoCategoria tipo);
    List<Categoria> findByTipoAndParentIsNullAndAtivaTrueOrderByNomeAsc(TipoCategoria tipo);
    List<Categoria> findByParentIdOrderByNomeAsc(String parentId);
    List<Categoria> findByAtivaTrueOrderByTipoAscNomeAsc();
    boolean existsByParentIsNullAndTipoAndNomeIgnoreCase(TipoCategoria tipo, String nome);
    boolean existsByParentIdAndTipoAndNomeIgnoreCase(String parentId, TipoCategoria tipo, String nome);
    boolean existsByParentIsNullAndTipoAndNomeIgnoreCaseAndIdNot(TipoCategoria tipo, String nome, String id);
    boolean existsByParentIdAndTipoAndNomeIgnoreCaseAndIdNot(String parentId, TipoCategoria tipo, String nome, String id);
}
