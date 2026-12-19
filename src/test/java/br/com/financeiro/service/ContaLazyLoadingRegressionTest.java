package br.com.financeiro.service;

import br.com.financeiro.common.Money;
import br.com.financeiro.conta.ContaFinanceira;
import br.com.financeiro.conta.ContaFinanceiraService;
import br.com.financeiro.conta.ContaResumo;
import br.com.financeiro.conta.TransferenciaResumo;
import br.com.financeiro.conta.TransferenciaService;
import br.com.financeiro.familia.GrupoFamiliar;
import br.com.financeiro.familia.GrupoFamiliarService;
import br.com.financeiro.pessoa.Pessoa;
import br.com.financeiro.pessoa.PessoaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(args = {"--no-cli"})
class ContaLazyLoadingRegressionTest {

    @Autowired PessoaService pessoaService;
    @Autowired GrupoFamiliarService grupoService;
    @Autowired ContaFinanceiraService contaService;
    @Autowired TransferenciaService transferenciaService;

    @Test
    void listarContasDeveFuncionarForaDeTransacaoParaPessoaEGrupo() {
        Pessoa p = pessoaService.cadastrar("Pessoa Lazy " + System.nanoTime(), null, null, null);
        GrupoFamiliar g = grupoService.criar("Grupo Lazy " + System.nanoTime(), null);
        grupoService.adicionarMembro(g.getId(), p.getId());

        ContaFinanceira contaPessoa = contaService.criar("Conta Pessoa Lazy", "DINHEIRO", "Banco XP", p.getId(), null,
                new BigDecimal("100.00"), LocalDate.now(), false);
        ContaFinanceira contaGrupo = contaService.criar("Conta Grupo Lazy", "CORRENTE", "Banco Y", null, g.getId(),
                new BigDecimal("250.00"), LocalDate.now(), false);

        // Chamada de serviço retorna DTOs prontos (sem lazy proxy) para uso pela CLI fora da transação.
        List<ContaResumo> resumos = contaService.listarResumos();

        ContaResumo rp = resumos.stream().filter(r -> r.getId().equals(contaPessoa.getId())).findFirst().orElseThrow();
        assertEquals("Conta Pessoa Lazy", rp.getNome());
        assertEquals("DINHEIRO", rp.getTipo());
        assertEquals("Banco XP", rp.getInstituicao());
        assertEquals(p.getNome(), rp.getProprietario());
        assertEquals("PESSOA", rp.getProprietarioTipo());
        assertEquals(Money.scale(new BigDecimal("100.00")), rp.getSaldoInicial());
        assertEquals(Money.scale(new BigDecimal("100.00")), rp.getSaldoAtual());
        assertTrue(rp.isAtiva());

        ContaResumo rg = resumos.stream().filter(r -> r.getId().equals(contaGrupo.getId())).findFirst().orElseThrow();
        assertEquals("Conta Grupo Lazy", rg.getNome());
        assertEquals(g.getNome(), rg.getProprietario());
        assertEquals("GRUPO", rg.getProprietarioTipo());
        assertEquals(Money.scale(new BigDecimal("250.00")), rg.getSaldoAtual());
        assertTrue(rg.isAtiva());
    }

    @Test
    void historicoTransferenciasDeveFuncionarForaDeTransacao() {
        Pessoa p = pessoaService.cadastrar("Pessoa Transf " + System.nanoTime(), null, null, null);
        ContaFinanceira a = contaService.criar("Origem Lazy", "DINHEIRO", null, p.getId(), null, new BigDecimal("100.00"), LocalDate.now(), false);
        ContaFinanceira b = contaService.criar("Destino Lazy", "DIGITAL", null, p.getId(), null, new BigDecimal("10.00"), LocalDate.now(), false);
        transferenciaService.transferir(a.getId(), b.getId(), new BigDecimal("30.00"), LocalDate.now(), "teste lazy");

        List<TransferenciaResumo> historico = transferenciaService.listarPorConta(a.getId());
        assertFalse(historico.isEmpty());
        TransferenciaResumo t = historico.get(0);
        assertEquals("Origem Lazy", t.getContaOrigemNome());
        assertEquals("Destino Lazy", t.getContaDestinoNome());
        assertEquals(Money.scale(new BigDecimal("30.00")), t.getValor());
        assertEquals("teste lazy", t.getObservacao());
        assertEquals("EFETIVADA", t.getStatus());
    }

    @Test
    void consultaSaldoResumoDeveFuncionarParaContaDeGrupo() {
        GrupoFamiliar g = grupoService.criar("Grupo Saldo " + System.nanoTime(), null);
        ContaFinanceira contaGrupo = contaService.criar("Conta Grupo Saldo", "POUPANCA", null, null, g.getId(),
                new BigDecimal("777.77"), LocalDate.now(), false);

        ContaResumo resumo = contaService.buscarResumo(contaGrupo.getId());
        assertEquals("Conta Grupo Saldo", resumo.getNome());
        assertEquals(g.getNome(), resumo.getProprietario());
        assertEquals("GRUPO", resumo.getProprietarioTipo());
        assertEquals(Money.scale(new BigDecimal("777.77")), resumo.getSaldoAtual());
    }
}