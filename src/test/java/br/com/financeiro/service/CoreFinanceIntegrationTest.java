package br.com.financeiro.service;

import br.com.financeiro.common.Money;
import br.com.financeiro.common.StatusMovimentacao;
import br.com.financeiro.common.TipoMovimentacao;
import br.com.financeiro.conta.ContaFinanceira;
import br.com.financeiro.conta.ContaFinanceiraService;
import br.com.financeiro.familia.GrupoFamiliar;
import br.com.financeiro.familia.GrupoFamiliarService;
import br.com.financeiro.movimentacao.MovimentacaoService;
import br.com.financeiro.pessoa.Pessoa;
import br.com.financeiro.pessoa.PessoaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class CoreFinanceIntegrationTest extends BaseIntegrationTest {

    @Autowired PessoaService pessoaService;
    @Autowired GrupoFamiliarService grupoService;
    @Autowired ContaFinanceiraService contaService;
    @Autowired MovimentacaoService movimentacaoService;
    @Autowired br.com.financeiro.conta.TransferenciaService transferenciaService;
    @Autowired br.com.financeiro.reserva.ReservaFinanceiraService reservaService;

    @Test
    void pessoaGrupoContaMovimentacaoESaldo() {
        Pessoa pai = pessoaService.cadastrar("Pai Teste", "Pai", null, null);
        Pessoa mae = pessoaService.cadastrar("Mae Teste", null, null, null);
        assertNotNull(pai.getId());
        assertEquals(2, pessoaService.listarTodas().stream().filter(p -> p.getNome().contains("Teste")).count());

        GrupoFamiliar g = grupoService.criar("Familia Principal", null);
        grupoService.adicionarMembro(g.getId(), pai.getId());
        grupoService.adicionarMembro(g.getId(), mae.getId());
        assertEquals(2, grupoService.listarMembros(g.getId()).size());

        // pessoa pode estar em varios grupos
        GrupoFamiliar g2 = grupoService.criar("Familia Avo", null);
        grupoService.adicionarMembro(g2.getId(), pai.getId());
        assertEquals(1, grupoService.listarMembros(g2.getId()).size());

        ContaFinanceira conta = contaService.criar("Carteira", "DINHEIRO", null, pai.getId(), null, new BigDecimal("1000.00"), LocalDate.now(), false);
        BigDecimal saldo0 = contaService.calcularSaldo(conta.getId());
        assertEquals(Money.scale(new BigDecimal("1000.00")), saldo0);

        movimentacaoService.registrar(TipoMovimentacao.ENTRADA, "Salario", new BigDecimal("500.00"), LocalDate.now(), LocalDate.now(), null, null, pai.getId(), conta.getId(), null, "PIX", null, StatusMovimentacao.EFETIVADA, null, null);
        movimentacaoService.registrar(TipoMovimentacao.DESPESA, "Mercado", new BigDecimal("200.00"), LocalDate.now(), LocalDate.now(), null, null, pai.getId(), conta.getId(), g.getId(), "DEBITO", null, StatusMovimentacao.EFETIVADA, null, null);

        BigDecimal saldo1 = contaService.calcularSaldo(conta.getId());
        assertEquals(Money.scale(new BigDecimal("1300.00")), saldo1);
    }

    @Test
    void transferenciaNaoViraReceitaNemDespesa() {
        Pessoa p = pessoaService.cadastrar("Joao", null, null, null);
        ContaFinanceira a = contaService.criar("A", "DINHEIRO", null, p.getId(), null, new BigDecimal("100.00"), LocalDate.now(), false);
        ContaFinanceira b = contaService.criar("B", "DIGITAL", null, p.getId(), null, new BigDecimal("50.00"), LocalDate.now(), false);

        transferenciaService.transferir(a.getId(), b.getId(), new BigDecimal("30.00"), LocalDate.now(), "ajuste");

        assertEquals(Money.scale(new BigDecimal("70.00")), contaService.calcularSaldo(a.getId()));
        assertEquals(Money.scale(new BigDecimal("80.00")), contaService.calcularSaldo(b.getId()));
        // nenhuma movimentação criada
        assertTrue(movimentacaoService.listarPorPessoa(p.getId()).isEmpty());
    }

    @Test
    void rateioDespesaCompartilhadaSomaExata() {
        Pessoa pai = pessoaService.cadastrar("Pai R", null, null, null);
        Pessoa mae = pessoaService.cadastrar("Mae R", null, null, null);
        Pessoa avo = pessoaService.cadastrar("Avo R", null, null, null);
        ContaFinanceira conta = contaService.criar("Conta R", "DINHEIRO", null, pai.getId(), null, new BigDecimal("1000.00"), LocalDate.now(), false);

        MovimentacaoService.RateioItem r1 = new MovimentacaoService.RateioItem(pai.getId(), new BigDecimal("300.00"));
        MovimentacaoService.RateioItem r2 = new MovimentacaoService.RateioItem(mae.getId(), new BigDecimal("300.00"));
        MovimentacaoService.RateioItem r3 = new MovimentacaoService.RateioItem(avo.getId(), new BigDecimal("300.00"));

        var mov = movimentacaoService.registrar(TipoMovimentacao.DESPESA, "Compra familiar", new BigDecimal("900.00"), LocalDate.now(), LocalDate.now(), null, null, pai.getId(), conta.getId(), null, "DINHEIRO", null, StatusMovimentacao.EFETIVADA, List.of(r1,r2,r3), "MANUAL");
        var partes = movimentacaoService.listarParticipacoes(mov.getId());
        assertEquals(3, partes.size());
        BigDecimal soma = partes.stream().map(p -> p.getValorResponsabilidade()).reduce(BigDecimal.ZERO, BigDecimal::add);
        assertEquals(Money.scale(new BigDecimal("900.00")), Money.scale(soma));

        // saldo debitou apenas uma vez (900) da conta de quem pagou
        assertEquals(Money.scale(new BigDecimal("100.00")), contaService.calcularSaldo(conta.getId()));
    }

    @Test
    void reservaDepositoRetiradaNaoAfetaDespesas() {
        Pessoa p = pessoaService.cadastrar("Res", null, null, null);
        ContaFinanceira conta = contaService.criar("Conta Res", "DINHEIRO", null, p.getId(), null, new BigDecimal("500.00"), LocalDate.now(), false);
        var reserva = reservaService.criar("Emergencia", null, p.getId(), null, new BigDecimal("1000.00"), BigDecimal.ZERO);
        reservaService.depositar(reserva.getId(), conta.getId(), new BigDecimal("200.00"), LocalDate.now(), null);
        assertEquals(Money.scale(new BigDecimal("300.00")), contaService.calcularSaldo(conta.getId()));
        assertEquals(Money.scale(new BigDecimal("200.00")), reservaService.buscar(reserva.getId()).getSaldo());
        // sem movimentações de despesa/receita
        assertTrue(movimentacaoService.listarPorPessoa(p.getId()).isEmpty());

        reservaService.retirar(reserva.getId(), conta.getId(), new BigDecimal("50.00"), LocalDate.now(), null);
        assertEquals(Money.scale(new BigDecimal("350.00")), contaService.calcularSaldo(conta.getId()));
        assertEquals(Money.scale(new BigDecimal("150.00")), reservaService.buscar(reserva.getId()).getSaldo());
    }
}
