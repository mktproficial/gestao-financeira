package br.com.financeiro.familia;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface GrupoFamiliarRepository extends JpaRepository<GrupoFamiliar, String> {
    List<GrupoFamiliar> findAllByOrderByNomeAsc();
    List<GrupoFamiliar> findByAtivoTrueOrderByNomeAsc();
}
