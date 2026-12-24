package br.com.financeiro.api.controller;

import br.com.financeiro.api.dto.input.PerfilUpdateRequest;
import br.com.financeiro.api.dto.output.PerfilResponse;
import br.com.financeiro.config.DemoDataSeeder;
import br.com.financeiro.perfil.PerfilPrincipalService;
import br.com.financeiro.pessoa.Pessoa;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class PerfilController {
    private final PerfilPrincipalService perfilService;
    private final DemoDataSeeder demoDataSeeder;

    public PerfilController(PerfilPrincipalService perfilService, DemoDataSeeder demoDataSeeder) {
        this.perfilService = perfilService;
        this.demoDataSeeder = demoDataSeeder;
    }

    @PostMapping("/perfil/popular-demo")
    public Map<String, Object> popularDemo() {
        boolean populado = demoDataSeeder.popularSeVazio();
        return Map.of(
                "populado", populado,
                "mensagem", populado
                        ? "Banco populado com 6 meses de dados financeiros realistas."
                        : "O banco já possui contas cadastradas; nenhum dado foi sobrescrito."
        );
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        return Map.of("status", "UP", "mode", "single-user");
    }

    @GetMapping("/auth/me")
    public PerfilResponse me(Authentication auth) {
        return toResp(auth, perfilService.obterOuCriarTitularPrincipal());
    }

    @GetMapping("/perfil")
    public PerfilResponse obterPerfil(Authentication auth) {
        return toResp(auth, perfilService.obterOuCriarTitularPrincipal());
    }

    @PutMapping("/perfil")
    public PerfilResponse atualizarPerfil(Authentication auth, @Valid @RequestBody PerfilUpdateRequest req) {
        Pessoa p = perfilService.atualizarTitular(req.nome(), req.apelido(), req.telefone(), req.observacoes());
        return toResp(auth, p);
    }

    private PerfilResponse toResp(Authentication auth, Pessoa p) {
        String user = auth != null ? auth.getName() : "admin";
        return new PerfilResponse(user, p.getId(), p.getNome(), p.getApelido(), p.getTelefone(), p.getObservacoes(), "BRL");
    }
}
