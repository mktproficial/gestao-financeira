package br.com.financeiro.conta;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface ContaFinanceiraRepository extends JpaRepository<ContaFinanceira, String> {

    @Query("select distinct c from ContaFinanceira c left join fetch c.pessoa left join fetch c.grupo order by c.nome asc")
    List<ContaFinanceira> findAllComProprietario();

    @Query("select distinct c from ContaFinanceira c left join fetch c.pessoa left join fetch c.grupo where c.ativa = true order by c.nome asc")
    List<ContaFinanceira> findAtivasComProprietario();

    @Query("select distinct c from ContaFinanceira c left join fetch c.pessoa left join fetch c.grupo where c.pessoa.id = :pessoaId order by c.nome asc")
    List<ContaFinanceira> findByPessoaIdComProprietario(String pessoaId);

    @Query("select distinct c from ContaFinanceira c left join fetch c.pessoa left join fetch c.grupo where c.grupo.id = :grupoId order by c.nome asc")
    List<ContaFinanceira> findByGrupoIdComProprietario(String grupoId);

    @Query("select c from ContaFinanceira c left join fetch c.pessoa left join fetch c.grupo where c.id = :id")
    Optional<ContaFinanceira> findByIdComProprietario(String id);

    List<ContaFinanceira> findAllByOrderByNomeAsc();
    List<ContaFinanceira> findByAtivaTrueOrderByNomeAsc();
    List<ContaFinanceira> findByPessoaIdOrderByNomeAsc(String pessoaId);
    List<ContaFinanceira> findByGrupoIdOrderByNomeAsc(String grupoId);
}