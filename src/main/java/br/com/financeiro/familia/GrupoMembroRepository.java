package br.com.financeiro.familia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;
public interface GrupoMembroRepository extends JpaRepository<GrupoMembro, String> {
    List<GrupoMembro> findByGrupoIdAndAtivoTrue(String grupoId);
    List<GrupoMembro> findByGrupoId(String grupoId);
    List<GrupoMembro> findByPessoaIdAndAtivoTrue(String pessoaId);
    Optional<GrupoMembro> findByGrupoIdAndPessoaId(String grupoId, String pessoaId);
    @Query("select gm from GrupoMembro gm join fetch gm.pessoa where gm.grupo.id = :grupoId and gm.ativo = true order by gm.pessoa.nome")
    List<GrupoMembro> findAtivosComPessoa(String grupoId);
}
