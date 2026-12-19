package br.com.financeiro.pessoa;

import br.com.financeiro.common.BusinessException;
import br.com.financeiro.auditoria.AuditoriaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class PessoaService {
    private final PessoaRepository repository;
    private final AuditoriaService auditoria;

    public PessoaService(PessoaRepository repository, AuditoriaService auditoria) {
        this.repository = repository;
        this.auditoria = auditoria;
    }

    @Transactional
    public Pessoa cadastrar(String nome, String apelido, String telefone, String observacoes) {
        if (nome == null || nome.isBlank()) throw new BusinessException("Nome é obrigatório.");
        Pessoa p = new Pessoa();
        p.setNome(nome.trim());
        p.setApelido(blankToNull(apelido));
        p.setTelefone(blankToNull(telefone));
        p.setObservacoes(blankToNull(observacoes));
        p.setAtivo(true);
        Pessoa saved = repository.save(p);
        auditoria.registrar("PESSOA", saved.getId(), "CRIACAO", null, savedResumo(saved), null);
        return saved;
    }

    @Transactional
    public Pessoa atualizar(String id, String nome, String apelido, String telefone, String observacoes) {
        Pessoa p = buscarPorId(id);
        String antes = savedResumo(p);
        if (nome == null || nome.isBlank()) throw new BusinessException("Nome é obrigatório.");
        p.setNome(nome.trim());
        p.setApelido(blankToNull(apelido));
        p.setTelefone(blankToNull(telefone));
        p.setObservacoes(blankToNull(observacoes));
        Pessoa saved = repository.save(p);
        auditoria.registrar("PESSOA", saved.getId(), "ALTERACAO", antes, savedResumo(saved), null);
        return saved;
    }

    @Transactional
    public void desativar(String id) {
        Pessoa p = buscarPorId(id);
        String antes = savedResumo(p);
        p.setAtivo(false);
        repository.save(p);
        auditoria.registrar("PESSOA", p.getId(), "DESATIVACAO", antes, savedResumo(p), null);
    }

    @Transactional
    public void reativar(String id) {
        Pessoa p = buscarPorId(id);
        String antes = savedResumo(p);
        p.setAtivo(true);
        repository.save(p);
        auditoria.registrar("PESSOA", p.getId(), "ALTERACAO", antes, savedResumo(p), "Reativação");
    }

    @Transactional(readOnly = true)
    public Pessoa buscarPorId(String id) {
        return repository.findById(id).orElseThrow(() -> new BusinessException("Pessoa não encontrada: " + id));
    }

    @Transactional(readOnly = true)
    public List<Pessoa> listarTodas() { return repository.findAllByOrderByNomeAsc(); }

    @Transactional(readOnly = true)
    public List<Pessoa> listarAtivas() { return repository.findByAtivoTrueOrderByNomeAsc(); }

    @Transactional(readOnly = true)
    public List<Pessoa> pesquisarPorNome(String termo) {
        if (termo == null || termo.isBlank()) return listarTodas();
        return repository.findByNomeContainingIgnoreCaseOrderByNomeAsc(termo.trim());
    }

    private String blankToNull(String s) { return (s == null || s.isBlank()) ? null : s.trim(); }

    private String savedResumo(Pessoa p) {
        return "{\"id\":\"" + p.getId() + "\",\"nome\":\"" + esc(p.getNome()) + "\",\"ativo\":" + p.isAtivo() + "}";
    }
    private String esc(String s) { return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\""); }
}
