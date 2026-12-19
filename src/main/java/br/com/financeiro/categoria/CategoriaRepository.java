package br.com.financeiro.categoria;
import br.com.financeiro.common.TipoCategoria;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CategoriaRepository extends JpaRepository<Categoria, String> {
    List<Categoria> findByParentIsNullOrderByTipoAscNomeAsc();
    List<Categoria> findByTipoAndParentIsNullAndAtivaTrueOrderByNomeAsc(TipoCategoria tipo);
    List<Categoria> findByParentIdOrderByNomeAsc(String parentId);
    List<Categoria> findByAtivaTrueOrderByTipoAscNomeAsc();
}
