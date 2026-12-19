package br.com.financeiro.auditoria;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AuditoriaRepository extends JpaRepository<Auditoria, String> {
    List<Auditoria> findTop200ByOrderByDataHoraDesc();
    List<Auditoria> findByEntidadeAndEntidadeIdOrderByDataHoraDesc(String entidade, String entidadeId);
}
