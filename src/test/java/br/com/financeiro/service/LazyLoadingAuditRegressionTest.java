package br.com.financeiro.service;

import br.com.financeiro.cartao.CartaoCreditoService;
import br.com.financeiro.common.StatusMovimentacao;
import br.com.financeiro.common.TipoMovimentacao;
import br.com.financeiro.conta.ContaFinanceiraService;
import br.com.financeiro.movimentacao.MovimentacaoService;
import br.com.financeiro.parcelamento.ParcelamentoService;
import br.com.financeiro.pessoa.PessoaService;
import br.com.financeiro.recorrencia.RecorrenciaService;
import br.com.financeiro.reserva.ReservaFinanceiraService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(args = {"--no-cli"})
class LazyLoadingAuditRegressionTest {

    @Autowired PessoaService pessoaService;
    @Autowired ContaFinanceiraService contaService;
    @Autowired MovimentacaoService movimentacaoService;
    @Autowired ReservaFinanceiraService reservaService;
    @Autowired CartaoCreditoService cartaoService;
    @Autowired ParcelamentoService parcelamentoService;
    @Autowired RecorrenciaService recorrenciaService;

    @Test
    void movimentacaoListarDetalharRateioSemSessao() {
        var p1 = pessoaService.cadastrar("Lazy Mov A " + System.nanoTime(), null, null, null);
        var p2 = pessoaService.cadastrar("Lazy Mov B " + System.nanoTime(), null, null, null);
        var conta = contaService.criar("Conta Mov Lazy", "DINHEIRO", null, p1.getId(), null, new BigDecimal("500.00"), LocalDate.now(), false);
        MovimentacaoService.RateioItem r1 = new MovimentacaoService.RateioItem(p1.getId(), new BigDecimal("30.00"));
        MovimentacaoService.RateioItem r2 = new MovimentacaoService.RateioItem(p2.getId(), new BigDecimal("20.00"));
        var mov = movimentacaoService.registrar(TipoMovimentacao.DESPESA, "Pizza", new BigDecimal("50.00"), LocalDate.now(), LocalDate.now(), null, null,
                p1.getId(), conta.getId(), null, "PIX", null, StatusMovimentacao.EFETIVADA, List.of(r1,r2), "MANUAL");
        movimentacaoService.registrarAcerto(mov.getId(), p2.getId(), p1.getId(), new BigDecimal("20.00"), LocalDate.now(), "acerto");

        var lista = movimentacaoService.listarRecentes();
        assertFalse(lista.isEmpty());
        var resumo = movimentacaoService.buscarResumo(mov.getId());
        assertEquals("Pizza", resumo.descricao);
        assertEquals(p1.getNome(), resumo.pessoaNome);
        assertEquals("Conta Mov Lazy", resumo.contaNome);

        var partes = movimentacaoService.listarParticipacoes(mov.getId());
        assertEquals(2, partes.size());
        assertTrue(partes.stream().anyMatch(p -> p.pessoaNome.equals(p2.getNome())));

        var acertos = movimentacaoService.listarAcertos(mov.getId());
        assertEquals(1, acertos.size());
        assertEquals(p2.getNome(), acertos.get(0).dePessoa);
        assertEquals(p1.getNome(), acertos.get(0).paraPessoa);
    }

    @Test
    void reservaCartaoParcelamentoRecorrenciaSemSessao() {
        var p = pessoaService.cadastrar("Lazy R " + System.nanoTime(), null, null, null);
        var conta = contaService.criar("Conta R Lazy", "DINHEIRO", null, p.getId(), null, new BigDecimal("1000.00"), LocalDate.now(), false);
        var reserva = reservaService.criar("Reserva Lazy", null, p.getId(), null, new BigDecimal("500.00"), BigDecimal.ZERO);
        reservaService.depositar(reserva.getId(), conta.getId(), new BigDecimal("100.00"), LocalDate.now(), "dep");
        var reservas = reservaService.listar();
        assertTrue(reservas.stream().anyMatch(r -> r.id.equals(reserva.getId()) && r.nomeDono.equals(p.getNome())));
        var hist = reservaService.historico(reserva.getId());
        assertFalse(hist.isEmpty());
        assertEquals("Conta R Lazy", hist.get(0).contaNome);

        var cartao = cartaoService.cadastrar("Cartao Lazy", "Banco", p.getId(), new BigDecimal("2000.00"), 10, 20);
        var cartoes = cartaoService.listar();
        assertTrue(cartoes.stream().anyMatch(c -> c.id.equals(cartao.getId()) && c.titularNome.equals(p.getNome())));

        var compra = parcelamentoService.criar("Compra Lazy", new BigDecimal("90.00"), 3, LocalDate.now(), LocalDate.now(), p.getId(), conta.getId(), null, null, null);
        var compras = parcelamentoService.listar();
        assertTrue(compras.stream().anyMatch(c -> c.id.equals(compra.getId()) && c.pessoaNome.equals(p.getNome())));

        var rec = recorrenciaService.criar("Rec Lazy", "DESPESA", new BigDecimal("30.00"), null, p.getId(), conta.getId(), null, "MENSAL", null, 5, LocalDate.now().minusMonths(1), null);
        recorrenciaService.gerarLancamentosPendentes(LocalDate.now().plusMonths(1));
        var pend = recorrenciaService.listarPendentes();
        assertTrue(pend.stream().anyMatch(l -> l.recorrenciaNome.equals("Rec Lazy")));
    }
}
