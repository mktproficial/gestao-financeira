package br.com.financeiro.auditoria;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AuditoriaService {
    private final AuditoriaRepository repository;

    public AuditoriaService(AuditoriaRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void registrar(String entidade, String entidadeId, String operacao, String antes, String depois, String justificativa) {
        Auditoria a = new Auditoria();
        a.setEntidade(entidade);
        a.setEntidadeId(entidadeId);
        a.setOperacao(operacao);
        a.setValoresAnteriores(antes);
        a.setValoresPosteriores(depois);
        a.setJustificativa(justificativa);
        a.setDataHora(LocalDateTime.now());
        repository.save(a);
    }

    @Transactional(readOnly = true)
    public List<Auditoria> listarRecentes() { return repository.findTop200ByOrderByDataHoraDesc(); }

    @Transactional(readOnly = true)
    public List<Auditoria> listarPorEntidade(String entidade, String entidadeId) {
        return repository.findByEntidadeAndEntidadeIdOrderByDataHoraDesc(entidade, entidadeId);
    }
}
