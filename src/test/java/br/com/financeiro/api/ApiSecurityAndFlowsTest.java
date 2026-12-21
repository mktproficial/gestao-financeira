package br.com.financeiro.api;

import br.com.financeiro.cartao.CartaoCredito;
import br.com.financeiro.cartao.CartaoCreditoService;
import br.com.financeiro.conta.ContaFinanceira;
import br.com.financeiro.conta.ContaFinanceiraService;
import br.com.financeiro.pessoa.Pessoa;
import br.com.financeiro.pessoa.PessoaService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("h2test")
class ApiSecurityAndFlowsTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper om;
    @Autowired PessoaService pessoaService;
    @Autowired ContaFinanceiraService contaService;
    @Autowired CartaoCreditoService cartaoService;

    @Test
    void deveExigirAutenticacaoERetornar401() throws Exception {
        mvc.perform(get("/api/pessoas")).andExpect(status().isUnauthorized());
    }

    @Test
    void deveRetornar401ComCredencialInvalida() throws Exception {
        mvc.perform(get("/api/pessoas").with(httpBasic("testadmin", "errada")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deveRetornar403ParaUsuarioSemRoleAdmin() throws Exception {
        mvc.perform(get("/api/pessoas").with(httpBasic("leitor", "leitpass123")))
                .andExpect(status().isForbidden());
    }

    @Test
    void deveValidarDtoCom400() throws Exception {
        mvc.perform(post("/api/pessoas")
                        .with(httpBasic("testadmin", "testpass123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors", not(empty())));
    }

    @Test
    void deveRetornar404QuandoRecursoNaoExiste() throws Exception {
        mvc.perform(get("/api/contas/{id}", "nao-existe").with(httpBasic("testadmin", "testpass123")))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveRetornar409ParaConflitoDeCategoriaDuplicada() throws Exception {
        String nome = "Categoria Duplicada " + UUID.randomUUID();
        String body = "{\"nome\":\"" + nome + "\",\"tipo\":\"DESPESA\"}";
        mvc.perform(post("/api/categorias").with(httpBasic("testadmin", "testpass123"))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/categorias").with(httpBasic("testadmin", "testpass123"))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict());
    }

    @Test
    void crudBasicoPessoaEConta() throws Exception {
        String pessoaBody = "{\"nome\":\"Pessoa API " + UUID.randomUUID() + "\",\"apelido\":\"Api\"}";
        MvcResult created = mvc.perform(post("/api/pessoas")
                        .with(httpBasic("testadmin", "testpass123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(pessoaBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", not(blankOrNullString())))
                .andReturn();
        String pessoaId = om.readTree(created.getResponse().getContentAsString()).get("id").asText();

        mvc.perform(get("/api/pessoas/{id}", pessoaId).with(httpBasic("testadmin", "testpass123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome", containsString("Pessoa API")));

        String contaBody = "{" +
                "\"nome\":\"Conta API\"," +
                "\"tipo\":\"CORRENTE\"," +
                "\"instituicao\":\"Banco\"," +
                "\"pessoaId\":\"" + pessoaId + "\"," +
                "\"saldoInicial\":100.00," +
                "\"dataReferenciaSaldo\":\"2026-01-01\"," +
                "\"permiteSaldoNegativo\":false}";
        mvc.perform(post("/api/contas")
                        .with(httpBasic("testadmin", "testpass123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(contaBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.saldoAtual", is(100.00)));
    }

    @Test
    void operacaoFinanceiraCritica_transferenciaSaldoEInsuficiente() throws Exception {
        Pessoa p = pessoaService.cadastrar("Pessoa Tx " + UUID.randomUUID(), null, null, null);
        ContaFinanceira a = contaService.criar("A", "DINHEIRO", null, p.getId(), null, new BigDecimal("100.00"), LocalDate.now(), false);
        ContaFinanceira b = contaService.criar("B", "DINHEIRO", null, p.getId(), null, new BigDecimal("10.00"), LocalDate.now(), false);

        String body = "{" +
                "\"contaOrigemId\":\"" + a.getId() + "\"," +
                "\"contaDestinoId\":\"" + b.getId() + "\"," +
                "\"valor\":30.00," +
                "\"data\":\"2026-01-10\"," +
                "\"observacao\":\"api\"}";
        mvc.perform(post("/api/transferencias")
                        .with(httpBasic("testadmin", "testpass123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.valor", is(30.00)));

        mvc.perform(get("/api/contas/{id}/saldo", a.getId()).with(httpBasic("testadmin", "testpass123")))
                .andExpect(status().isOk()).andExpect(content().string("70.00"));
        mvc.perform(get("/api/contas/{id}/saldo", b.getId()).with(httpBasic("testadmin", "testpass123")))
                .andExpect(status().isOk()).andExpect(content().string("40.00"));

        String insuf = "{" +
                "\"contaOrigemId\":\"" + a.getId() + "\"," +
                "\"contaDestinoId\":\"" + b.getId() + "\"," +
                "\"valor\":999.00," +
                "\"data\":\"2026-01-11\"}";
        mvc.perform(post("/api/transferencias").with(httpBasic("testadmin", "testpass123"))
                        .contentType(MediaType.APPLICATION_JSON).content(insuf))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void pagamentoFaturaEParcelaDireta() throws Exception {
        Pessoa p = pessoaService.cadastrar("Pessoa Parc " + UUID.randomUUID(), null, null, null);
        ContaFinanceira conta = contaService.criar("Conta Parc", "CORRENTE", null, p.getId(), null, new BigDecimal("500.00"), LocalDate.now(), false);
        CartaoCredito cartao = cartaoService.cadastrar("Cartao API", "Banco", p.getId(), new BigDecimal("1000.00"), 10, 20);

        String compraCartao = "{" +
                "\"descricao\":\"Compra Cartao\"," +
                "\"valorTotal\":90.00," +
                "\"quantidadeParcelas\":3," +
                "\"dataCompra\":\"2026-01-05\"," +
                "\"primeiraCompetencia\":\"2026-01-05\"," +
                "\"pessoaId\":\"" + p.getId() + "\"," +
                "\"cartaoId\":\"" + cartao.getId() + "\"}";
        mvc.perform(post("/api/compras-parceladas")
                        .with(httpBasic("testadmin", "testpass123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(compraCartao))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.quantidadeParcelas", is(3)));

        MvcResult faturas = mvc.perform(get("/api/cartoes/{id}/faturas", cartao.getId()).param("abertas", "true")
                        .with(httpBasic("testadmin", "testpass123")))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode arr = om.readTree(faturas.getResponse().getContentAsString());
        assertTrue(arr.size() > 0);
        String faturaId = arr.get(0).get("id").asText();
        BigDecimal saldoAberto = arr.get(0).get("saldoAberto").decimalValue();
        assertTrue(saldoAberto.compareTo(BigDecimal.ZERO) > 0);

        String pagamentoFatura = "{" +
                "\"contaId\":\"" + conta.getId() + "\"," +
                "\"valor\":" + saldoAberto.toPlainString() + "," +
                "\"data\":\"2026-01-20\",\"observacao\":\"pg\"}";
        mvc.perform(post("/api/cartoes/faturas/{faturaId}/pagamentos", faturaId)
                        .with(httpBasic("testadmin", "testpass123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(pagamentoFatura))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.valor", is(saldoAberto.doubleValue())));

        String compraDireta = "{" +
                "\"descricao\":\"Compra Direta\"," +
                "\"valorTotal\":50.00," +
                "\"quantidadeParcelas\":2," +
                "\"dataCompra\":\"2026-01-05\"," +
                "\"primeiraCompetencia\":\"2026-01-05\"," +
                "\"pessoaId\":\"" + p.getId() + "\"," +
                "\"contaId\":\"" + conta.getId() + "\"}";
        MvcResult compraRes = mvc.perform(post("/api/compras-parceladas")
                        .with(httpBasic("testadmin", "testpass123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(compraDireta))
                .andExpect(status().isCreated()).andReturn();
        String compraId = om.readTree(compraRes.getResponse().getContentAsString()).get("id").asText();

        MvcResult parcelasRes = mvc.perform(get("/api/compras-parceladas/{id}/parcelas", compraId)
                        .with(httpBasic("testadmin", "testpass123")))
                .andExpect(status().isOk()).andReturn();
        JsonNode parcelas = om.readTree(parcelasRes.getResponse().getContentAsString());
        String parcelaId = parcelas.get(0).get("id").asText();
        mvc.perform(post("/api/compras-parceladas/parcelas/{parcelaId}/pagar", parcelaId)
                        .with(httpBasic("testadmin", "testpass123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"dataPagamento\":\"2026-01-06\"}"))
                .andExpect(status().isNoContent());
    }

    @Test
    void dividaPagamentoERegraNegocio() throws Exception {
        Pessoa p = pessoaService.cadastrar("Pessoa Div " + UUID.randomUUID(), null, null, null);
        ContaFinanceira conta = contaService.criar("Conta Div", "CORRENTE", null, p.getId(), null, new BigDecimal("100.00"), LocalDate.now(), false);
        String criar = "{" +
                "\"descricao\":\"Emprestimo\"," +
                "\"tipo\":\"PESSOAL\"," +
                "\"natureza\":\"PAGAR\"," +
                "\"credor\":\"Banco\"," +
                "\"devedor\":\"Eu\"," +
                "\"pessoaRelacionadaId\":\"" + p.getId() + "\"," +
                "\"valorOriginal\":80.00," +
                "\"dataInicio\":\"2026-01-01\"}";
        MvcResult res = mvc.perform(post("/api/dividas").with(httpBasic("testadmin", "testpass123"))
                        .contentType(MediaType.APPLICATION_JSON).content(criar))
                .andExpect(status().isCreated()).andReturn();
        String dividaId = om.readTree(res.getResponse().getContentAsString()).get("id").asText();

        String pagar = "{" +
                "\"contaId\":\"" + conta.getId() + "\"," +
                "\"dataPagamento\":\"2026-01-10\"," +
                "\"valorPrincipal\":50.00," +
                "\"valorJuros\":0.00," +
                "\"valorMulta\":0.00," +
                "\"valorDesconto\":0.00}";
        mvc.perform(post("/api/dividas/{id}/pagamentos", dividaId).with(httpBasic("testadmin", "testpass123"))
                        .contentType(MediaType.APPLICATION_JSON).content(pagar))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.valorTotal", is(50.00)));

        String pagarDemais = "{" +
                "\"contaId\":\"" + conta.getId() + "\"," +
                "\"dataPagamento\":\"2026-01-11\"," +
                "\"valorPrincipal\":999.00}";
        mvc.perform(post("/api/dividas/{id}/pagamentos", dividaId).with(httpBasic("testadmin", "testpass123"))
                        .contentType(MediaType.APPLICATION_JSON).content(pagarDemais))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void relatorioGerarDownloadEValidacao() throws Exception {
        String body = "{\"inicio\":\"2026-01-01\",\"fim\":\"2026-01-31\",\"porCaixa\":false,\"formato\":\"PDF\"}";
        MvcResult res = mvc.perform(post("/api/relatorios/movimentacoes")
                        .with(httpBasic("testadmin", "testpass123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.arquivo", endsWith(".pdf")))
                .andReturn();
        String arquivo = om.readTree(res.getResponse().getContentAsString()).get("arquivo").asText();
        assertTrue(arquivo.matches("[a-zA-Z0-9._-]+\\.pdf"));

        mvc.perform(get("/api/relatorios/arquivos/{nome}", arquivo)
                        .with(httpBasic("testadmin", "testpass123")))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString("attachment")));

        mvc.perform(get("/api/relatorios/arquivos/{nome}", "../pom.xml")
                        .with(httpBasic("testadmin", "testpass123")))
                .andExpect(status().isBadRequest());

        String invalido = "{\"inicio\":\"2026-01-01\",\"fim\":\"2026-01-31\",\"porCaixa\":false,\"formato\":\"TXT\"}";
        mvc.perform(post("/api/relatorios/movimentacoes").with(httpBasic("testadmin", "testpass123"))
                        .contentType(MediaType.APPLICATION_JSON).content(invalido))
                .andExpect(status().isBadRequest());
    }

    @Test
    void backupRestoreProtegidoEValidado() throws Exception {
        mvc.perform(post("/api/backups/restaurar")
                        .with(httpBasic("testadmin", "testpass123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"backupId\":\"x\",\"confirmado\":true,\"confirmacaoTexto\":\"NAO\"}"))
                .andExpect(status().isUnprocessableEntity());

        mvc.perform(post("/api/backups/restaurar")
                        .with(httpBasic("testadmin", "testpass123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"backupId\":\"inexistente\",\"confirmado\":true,\"confirmacaoTexto\":\"RESTAURAR\"}"))
                .andExpect(status().isNotFound());

        mvc.perform(post("/api/backups").with(httpBasic("testadmin", "testpass123")))
                .andExpect(status().is(anyOf(is(201), is(422))));

        mvc.perform(post("/api/backups/restaurar")
                        .with(httpBasic("leitor", "leitpass123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"backupId\":\"x\",\"confirmado\":true,\"confirmacaoTexto\":\"RESTAURAR\"}"))
                .andExpect(status().isForbidden());
    }
}
