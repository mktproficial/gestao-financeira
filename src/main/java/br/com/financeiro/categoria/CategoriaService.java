package br.com.financeiro.categoria;

import br.com.financeiro.auditoria.AuditoriaService;
import br.com.financeiro.common.BusinessException;
import br.com.financeiro.common.Money;
import br.com.financeiro.common.TipoCategoria;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class CategoriaService {
    private final CategoriaRepository repo;
    private final AuditoriaService auditoria;

    public CategoriaService(CategoriaRepository repo, AuditoriaService auditoria) {
        this.repo = repo;
        this.auditoria = auditoria;
    }

    @Transactional
    public Categoria criar(String nome, TipoCategoria tipo, String parentId) {
        return criar(nome, tipo, parentId, null, null);
    }

    @Transactional
    public Categoria criar(String nome, TipoCategoria tipo, String parentId, String cor, BigDecimal limiteMensal) {
        if (nome == null || nome.isBlank()) throw new BusinessException("Nome da categoria é obrigatório.");
        if (tipo == null) throw new BusinessException("Tipo da categoria é obrigatório.");
        if (limiteMensal != null && limiteMensal.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("Limite mensal da categoria não pode ser negativo.");
        }
        Categoria c = new Categoria();
        c.setNome(nome.trim());
        c.setTipo(tipo);
        c.setAtiva(true);
        c.setPadrao(false);
        c.setCor(cor == null || cor.isBlank() ? (tipo == TipoCategoria.ENTRADA ? "#10B981" : "#6366F1") : cor.trim());
        c.setLimiteMensal(limiteMensal == null ? null : Money.scale(limiteMensal));
        if (parentId != null && !parentId.isBlank()) {
            Categoria parent = repo.findById(parentId).orElseThrow(() -> new BusinessException("Categoria pai não encontrada."));
            if (parent.getParent() != null) throw new BusinessException("Apenas um nível de subcategoria é suportado.");
            if (parent.getTipo() != tipo) throw new BusinessException("Subcategoria deve ter o mesmo tipo da categoria pai.");
            c.setParent(parent);
            boolean existe = repo.existsByParentIdAndTipoAndNomeIgnoreCase(parent.getId(), tipo, c.getNome());
            if (existe) throw new BusinessException("Já existe categoria com esse nome para o mesmo pai e tipo.");
        } else {
            boolean existe = repo.existsByParentIsNullAndTipoAndNomeIgnoreCase(tipo, c.getNome());
            if (existe) throw new BusinessException("Já existe categoria com esse nome para o mesmo pai e tipo.");
        }
        Categoria saved = repo.save(c);
        auditoria.registrar("CATEGORIA", saved.getId(), "CRIACAO", null,
                "{\"nome\":\"" + esc(saved.getNome()) + "\",\"tipo\":\"" + saved.getTipo() + "\"}", null);
        return saved;
    }

    @Transactional
    public Categoria atualizar(String id, String nome) {
        Categoria c = buscar(id);
        return atualizar(id, nome, c.getCor(), c.getLimiteMensal());
    }

    @Transactional
    public Categoria atualizar(String id, String nome, String cor, BigDecimal limiteMensal) {
        Categoria c = buscar(id);
        if (nome == null || nome.isBlank()) throw new BusinessException("Nome da categoria é obrigatório.");
        if (limiteMensal != null && limiteMensal.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("Limite mensal da categoria não pode ser negativo.");
        }
        String novoNome = nome.trim();
        boolean duplicada = c.getParent() == null
                ? repo.existsByParentIsNullAndTipoAndNomeIgnoreCaseAndIdNot(c.getTipo(), novoNome, c.getId())
                : repo.existsByParentIdAndTipoAndNomeIgnoreCaseAndIdNot(c.getParent().getId(), c.getTipo(), novoNome, c.getId());
        if (duplicada) throw new BusinessException("Já existe categoria com esse nome para o mesmo pai e tipo.");
        String antes = "{\"nome\":\"" + esc(c.getNome()) + "\"}";
        c.setNome(novoNome);
        if (cor != null && !cor.isBlank()) {
            c.setCor(cor.trim());
        }
        c.setLimiteMensal(limiteMensal == null ? null : Money.scale(limiteMensal));
        Categoria saved = repo.save(c);
        auditoria.registrar("CATEGORIA", saved.getId(), "ALTERACAO", antes, "{\"nome\":\"" + esc(saved.getNome()) + "\"}", null);
        return saved;
    }

    @Transactional
    public void desativar(String id) {
        Categoria c = buscar(id);
        c.setAtiva(false);
        repo.save(c);
        auditoria.registrar("CATEGORIA", c.getId(), "DESATIVACAO", null, null, null);
    }

    @Transactional
    public void reativar(String id) {
        Categoria c = buscar(id);
        c.setAtiva(true);
        repo.save(c);
        auditoria.registrar("CATEGORIA", c.getId(), "REATIVACAO", null, null, null);
    }

    @Transactional(readOnly = true) public Categoria buscar(String id) { return repo.findById(id).orElseThrow(() -> new BusinessException("Categoria não encontrada.")); }
    @Transactional(readOnly = true) public List<Categoria> listarRaizes() { return repo.findByParentIsNullOrderByTipoAscNomeAsc(); }
    @Transactional(readOnly = true) public List<Categoria> listarRaizes(TipoCategoria tipo) { return repo.findByTipoAndParentIsNullOrderByNomeAsc(tipo); }
    @Transactional(readOnly = true) public List<Categoria> listarRaizesAtivas(TipoCategoria tipo) { return repo.findByTipoAndParentIsNullAndAtivaTrueOrderByNomeAsc(tipo); }
    @Transactional(readOnly = true) public List<Categoria> listarSubcategorias(String parentId) { return repo.findByParentIdOrderByNomeAsc(parentId); }
    @Transactional(readOnly = true) public List<Categoria> listarAtivas() { return repo.findByAtivaTrueOrderByTipoAscNomeAsc(); }
    private String esc(String s) { return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\""); }
}
