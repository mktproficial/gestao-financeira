package br.com.financeiro.api.controller;

import br.com.financeiro.api.dto.input.CartaoRequest;
import br.com.financeiro.api.dto.input.PagamentoFaturaRequest;
import br.com.financeiro.api.dto.output.*;
import br.com.financeiro.cartao.CartaoCreditoService;
import br.com.financeiro.cartao.FaturaCartao;
import br.com.financeiro.common.Money;
import br.com.financeiro.perfil.PerfilPrincipalService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/cartoes")
public class CartaoController {
    private final CartaoCreditoService service;
    private final PerfilPrincipalService perfilService;

    public CartaoController(CartaoCreditoService service, PerfilPrincipalService perfilService) {
        this.service = service;
        this.perfilService = perfilService;
    }

    @PostMapping
    public ResponseEntity<CartaoResponse> criar(@Valid @RequestBody CartaoRequest req) {
        String titularId = perfilService.resolverPessoaId(req.titularPessoaId());
        var c = service.cadastrar(req.nome(), req.instituicao(), titularId, req.limiteTotal(), req.diaFechamento(), req.diaVencimento());
        return ResponseEntity.created(URI.create("/api/cartoes/" + c.getId()))
                .body(toResp(c.getId(), c.getNome(), c.getInstituicao(), c.getTitular().getNome(), c.getLimiteTotal(), c.getDiaFechamento(), c.getDiaVencimento(), c.isAtivo()));
    }

    @GetMapping
    public List<CartaoResponse> listar() {
        return service.listar().stream()
                .map(c -> toResp(c.id, c.nome, c.instituicao, c.titularNome, c.limiteTotal, c.diaFechamento, c.diaVencimento, c.ativo))
                .toList();
    }

    @GetMapping("/{id}")
    public CartaoResponse buscar(@PathVariable String id) {
        var c = service.buscar(id);
        return toResp(c.getId(), c.getNome(), c.getInstituicao(), c.getTitular().getNome(), c.getLimiteTotal(), c.getDiaFechamento(), c.getDiaVencimento(), c.isAtivo());
    }

    @PutMapping("/{id}")
    public CartaoResponse atualizar(@PathVariable String id, @Valid @RequestBody CartaoRequest req) {
        var c = service.atualizar(id, req.nome(), req.instituicao(), req.limiteTotal(), req.diaFechamento(), req.diaVencimento(), req.ativo() == null || req.ativo());
        return toResp(c.getId(), c.getNome(), c.getInstituicao(), c.getTitular().getNome(), c.getLimiteTotal(), c.getDiaFechamento(), c.getDiaVencimento(), c.isAtivo());
    }

    @GetMapping("/{id}/limite-disponivel")
    public BigDecimal limiteDisponivel(@PathVariable String id) {
        return service.calcularLimiteDisponivel(id);
    }

    @GetMapping("/{id}/faturas")
    public List<FaturaCartaoResponse> faturas(@PathVariable String id, @RequestParam(required = false, defaultValue = "false") boolean abertas) {
        List<FaturaCartao> list = abertas ? service.listarFaturasAbertas(id) : service.listarFaturas(id);
        return list.stream().map(this::toFatura).toList();
    }

    @PostMapping("/faturas/{faturaId}/pagamentos")
    public ResponseEntity<PagamentoFaturaResponse> pagarFatura(@PathVariable String faturaId, @Valid @RequestBody PagamentoFaturaRequest req) {
        var p = service.pagarFatura(faturaId, req.contaId(), req.valor(), req.data(), req.observacao());
        var body = new PagamentoFaturaResponse(p.getId(), faturaId, req.contaId(), p.getDataPagamento(), p.getValor(), p.getObservacao());
        return ResponseEntity.status(201).body(body);
    }

    @GetMapping("/faturas/{faturaId}/pagamentos")
    public List<PagamentoFaturaResponse> pagamentos(@PathVariable String faturaId) {
        return service.listarPagamentos(faturaId).stream()
                .map(p -> new PagamentoFaturaResponse(p.getId(), p.getFatura().getId(), p.getConta().getId(), p.getDataPagamento(), p.getValor(), p.getObservacao()))
                .toList();
    }

    @PostMapping("/fechar-faturas-vencidas")
    public ResponseEntity<Void> fecharVencidas() {
        service.fecharFaturasVencidas();
        return ResponseEntity.noContent().build();
    }

    private CartaoResponse toResp(String id, String nome, String inst, String titular, BigDecimal limite, int fechamento, int venc, boolean ativo) {
        BigDecimal limiteDisp = service.calcularLimiteDisponivel(id);
        BigDecimal aberto = Money.scale(Money.nvl(limite).subtract(Money.nvl(limiteDisp)).max(BigDecimal.ZERO));
        return new CartaoResponse(id, nome, inst, titular, Money.scale(limite), limiteDisp, aberto, fechamento, venc, ativo);
    }

    private FaturaCartaoResponse toFatura(FaturaCartao f) {
        return new FaturaCartaoResponse(f.getId(), f.getCartao().getId(), f.getCompetenciaAno(), f.getCompetenciaMes(),
                f.getDataFechamento(), f.getDataVencimento(), f.getValorTotal(), f.getValorPago(), f.getSaldoAberto(), f.getStatus());
    }
}
