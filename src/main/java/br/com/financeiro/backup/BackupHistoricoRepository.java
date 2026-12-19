package br.com.financeiro.backup;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface BackupHistoricoRepository extends JpaRepository<BackupHistorico,String> {
    List<BackupHistorico> findTop50ByOrderByCriadoEmDesc();
}
