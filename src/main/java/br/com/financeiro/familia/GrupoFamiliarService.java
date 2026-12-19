package br.com.financeiro.familia;
import br.com.financeiro.auditoria.AuditoriaService;
import br.com.financeiro.common.BusinessException;
import br.com.financeiro.pessoa.Pessoa;
import br.com.financeiro.pessoa.PessoaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;

@Service
public class GrupoFamiliarService {
    private final GrupoFamiliarRepository repo;
    private final GrupoMembroRepository membroRepo;
    private final PessoaRepository pessoaRepo;
    private final AuditoriaService auditoria;
    public GrupoFamiliarService(GrupoFamiliarRepository repo, GrupoMembroRepository membroRepo, PessoaRepository pessoaRepo, AuditoriaService auditoria){
        this.repo=repo; this.membroRepo=membroRepo; this.pessoaRepo=pessoaRepo; this.auditoria=auditoria;
    }

    @Transactional
    public GrupoFamiliar criar(String nome, String descricao){
        if (nome==null || nome.isBlank()) throw new BusinessException("Nome do grupo é obrigatório.");
        GrupoFamiliar g = new GrupoFamiliar();
        g.setNome(nome.trim());
        g.setDescricao(descricao==null||descricao.isBlank()?null:descricao.trim());
        g.setAtivo(true);
        GrupoFamiliar saved = repo.save(g);
        auditoria.registrar("GRUPO_FAMILIAR", saved.getId(), "CRIACAO", null, "{\"nome\":\""+esc(saved.getNome())+"\"}", null);
        return saved;
    }

    @Transactional
    public GrupoFamiliar atualizar(String id, String nome, String descricao){
        GrupoFamiliar g = buscar(id);
        if (nome==null || nome.isBlank()) throw new BusinessException("Nome do grupo é obrigatório.");
        String antes = "{\"nome\":\""+esc(g.getNome())+"\"}";
        g.setNome(nome.trim());
        g.setDescricao(descricao==null||descricao.isBlank()?null:descricao.trim());
        GrupoFamiliar saved = repo.save(g);
        auditoria.registrar("GRUPO_FAMILIAR", saved.getId(), "ALTERACAO", antes, "{\"nome\":\""+esc(saved.getNome())+"\"}", null);
        return saved;
    }

    @Transactional
    public void arquivar(String id){
        GrupoFamiliar g = buscar(id);
        g.setAtivo(false);
        repo.save(g);
        auditoria.registrar("GRUPO_FAMILIAR", g.getId(), "EXCLUSAO_LOGICA", null, null, "Grupo arquivado");
    }

    @Transactional
    public GrupoMembro adicionarMembro(String grupoId, String pessoaId){
        GrupoFamiliar g = buscar(grupoId);
        Pessoa p = pessoaRepo.findById(pessoaId).orElseThrow(() -> new BusinessException("Pessoa não encontrada."));
        GrupoMembro existente = membroRepo.findByGrupoIdAndPessoaId(grupoId, pessoaId).orElse(null);
        if (existente != null) {
            if (existente.isAtivo()) throw new BusinessException("Pessoa já participa deste grupo.");
            existente.setAtivo(true);
            existente.setDataSaida(null);
            existente.setDataEntrada(LocalDate.now());
            GrupoMembro saved = membroRepo.save(existente);
            auditoria.registrar("GRUPO_MEMBRO", saved.getId(), "ALTERACAO", null, "{\"acao\":\"reativado\"}", null);
            return saved;
        }
        GrupoMembro gm = new GrupoMembro();
        gm.setGrupo(g); gm.setPessoa(p); gm.setAtivo(true); gm.setDataEntrada(LocalDate.now());
        GrupoMembro saved = membroRepo.save(gm);
        auditoria.registrar("GRUPO_MEMBRO", saved.getId(), "CRIACAO", null, "{\"grupo\":\""+esc(g.getNome())+"\",\"pessoa\":\""+esc(p.getNome())+"\"}", null);
        return saved;
    }

    @Transactional
    public void removerMembro(String grupoId, String pessoaId){
        GrupoMembro gm = membroRepo.findByGrupoIdAndPessoaId(grupoId, pessoaId)
                .orElseThrow(() -> new BusinessException("Vínculo não encontrado."));
        if (!gm.isAtivo()) return;
        gm.setAtivo(false);
        gm.setDataSaida(LocalDate.now());
        membroRepo.save(gm);
        auditoria.registrar("GRUPO_MEMBRO", gm.getId(), "EXCLUSAO_LOGICA", null, null, "Membro removido do grupo (histórico preservado)");
    }

    @Transactional(readOnly=true) public GrupoFamiliar buscar(String id){ return repo.findById(id).orElseThrow(() -> new BusinessException("Grupo não encontrado.")); }
    @Transactional(readOnly=true) public List<GrupoFamiliar> listar(){ return repo.findAllByOrderByNomeAsc(); }
    @Transactional(readOnly=true) public List<GrupoFamiliar> listarAtivos(){ return repo.findByAtivoTrueOrderByNomeAsc(); }
    @Transactional(readOnly=true) public List<GrupoMembro> listarMembros(String grupoId){ return membroRepo.findAtivosComPessoa(grupoId); }
    @Transactional(readOnly=true) public List<GrupoMembro> listarHistoricoMembros(String grupoId){ return membroRepo.findByGrupoId(grupoId); }
    private String esc(String s){ return s==null?"":s.replace("\\","\\\\").replace("\"","\\\""); }
}
