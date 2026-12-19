package br.com.financeiro.pessoa;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PessoaRepository extends JpaRepository<Pessoa, String> {
    List<Pessoa> findByNomeContainingIgnoreCaseOrderByNomeAsc(String nome);
    List<Pessoa> findAllByOrderByNomeAsc();
    List<Pessoa> findByAtivoTrueOrderByNomeAsc();
}
