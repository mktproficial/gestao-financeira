package br.com.financeiro.perfil;

import br.com.financeiro.pessoa.Pessoa;
import br.com.financeiro.pessoa.PessoaRepository;
import br.com.financeiro.pessoa.PessoaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
public class PerfilPrincipalService {
    private final PessoaRepository pessoaRepo;
    private final PessoaService pessoaService;

    public PerfilPrincipalService(PessoaRepository pessoaRepo, PessoaService pessoaService) {
        this.pessoaRepo = pessoaRepo;
        this.pessoaService = pessoaService;
    }

    /**
     * Garante que exista um titular principal no modo monousuário.
     * Se ainda não houver nenhuma pessoa cadastrada, cria automaticamente "Titular Principal".
     */
    @Transactional
    public Pessoa obterOuCriarTitularPrincipal() {
        List<Pessoa> ativas = pessoaRepo.findByAtivoTrueOrderByNomeAsc();
        if (!ativas.isEmpty()) {
            return ativas.stream()
                    .min(Comparator.comparing(Pessoa::getCreatedAt))
                    .orElse(ativas.get(0));
        }
        List<Pessoa> todas = pessoaRepo.findAllByOrderByNomeAsc();
        if (!todas.isEmpty()) {
            Pessoa primeira = todas.get(0);
            primeira.setAtivo(true);
            return pessoaRepo.save(primeira);
        }
        return pessoaService.cadastrar("Titular Principal", "Principal", null, "Usuário principal do sistema financeiro pessoal");
    }

    @Transactional
    public String resolverPessoaId(String pessoaId) {
        if (pessoaId != null && !pessoaId.isBlank()) {
            return pessoaId.trim();
        }
        return obterOuCriarTitularPrincipal().getId();
    }

    @Transactional
    public Pessoa atualizarTitular(String nome, String apelido, String telefone, String observacoes) {
        Pessoa titular = obterOuCriarTitularPrincipal();
        return pessoaService.atualizar(titular.getId(), nome, apelido, telefone, observacoes);
    }
}
