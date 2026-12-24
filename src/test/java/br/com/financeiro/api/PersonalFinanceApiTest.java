package br.com.financeiro.api;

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

import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("h2test")
class PersonalFinanceApiTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper om;

    @Test
    void perfilSingleUserBootstrapEAtualizacao() throws Exception {
        mvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("UP")))
                .andExpect(jsonPath("$.mode", is("single-user")));

        mvc.perform(get("/api/auth/me").with(httpBasic("testadmin", "testpass123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username", is("testadmin")))
                .andExpect(jsonPath("$.pessoaId", not(blankOrNullString())))
                .andExpect(jsonPath("$.moeda", is("BRL")));

        mvc.perform(put("/api/perfil")
                        .with(httpBasic("testadmin", "testpass123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Guilherme\",\"apelido\":\"Gui\",\"telefone\":\"11999990000\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome", is("Guilherme")))
                .andExpect(jsonPath("$.apelido", is("Gui")));
    }

    @Test
    void fluxoCompletoMonousuario_contaMovimentacaoEdicaoOrcamentoReservaEDashboard() throws Exception {
        // 1. Criar conta sem informar pessoaId (auto-resolve titular principal)
        String contaBody = "{" +
                "\"nome\":\"Nubank Principal " + UUID.randomUUID().toString().substring(0, 6) + "\"," +
                "\"tipo\":\"DIGITAL\"," +
                "\"instituicao\":\"Nubank\"," +
                "\"saldoInicial\":2000.00," +
                "\"dataReferenciaSaldo\":\"2026-12-01\"," +
                "\"permiteSaldoNegativo\":false}";
        MvcResult contaRes = mvc.perform(post("/api/contas")
                        .with(httpBasic("testadmin", "testpass123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(contaBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.saldoAtual", is(2000.00)))
                .andReturn();
        String contaId = om.readTree(contaRes.getResponse().getContentAsString()).get("id").asText();

        // Desativar e reativar conta
        mvc.perform(patch("/api/contas/{id}/desativar", contaId).with(httpBasic("testadmin", "testpass123")))
                .andExpect(status().isNoContent());
        mvc.perform(patch("/api/contas/{id}/reativar", contaId).with(httpBasic("testadmin", "testpass123")))
                .andExpect(status().isNoContent());

        // 2. Criar categoria com cor e limite mensal
        String catNome = "Mercado Teste " + UUID.randomUUID().toString().substring(0, 6);
        MvcResult catRes = mvc.perform(post("/api/categorias")
                        .with(httpBasic("testadmin", "testpass123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"" + catNome + "\",\"tipo\":\"DESPESA\",\"cor\":\"#F59E0B\",\"limiteMensal\":500.00}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.cor", is("#F59E0B")))
                .andExpect(jsonPath("$.limiteMensal", is(500.00)))
                .andReturn();
        String categoriaId = om.readTree(catRes.getResponse().getContentAsString()).get("id").asText();

        // 3. Criar movimentacao de entrada e despesa pendente (sem pessoaId!)
        String entradaBody = "{" +
                "\"tipo\":\"ENTRADA\"," +
                "\"descricao\":\"Freela Dezembro\"," +
                "\"valor\":1500.00," +
                "\"dataCompetencia\":\"2026-12-05\"," +
                "\"contaId\":\"" + contaId + "\"," +
                "\"formaPagamento\":\"PIX\"," +
                "\"status\":\"EFETIVADA\"}";
        mvc.perform(post("/api/movimentacoes")
                        .with(httpBasic("testadmin", "testpass123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(entradaBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.contaId", is(contaId)))
                .andExpect(jsonPath("$.formaPagamento", is("PIX")));

        String despesaBody = "{" +
                "\"tipo\":\"DESPESA\"," +
                "\"descricao\":\"Supermercado Semanal\"," +
                "\"valor\":300.00," +
                "\"dataCompetencia\":\"2026-12-10\"," +
                "\"categoriaId\":\"" + categoriaId + "\"," +
                "\"contaId\":\"" + contaId + "\"," +
                "\"formaPagamento\":\"DEBITO\"," +
                "\"status\":\"PENDENTE\"}";
        MvcResult despRes = mvc.perform(post("/api/movimentacoes")
                        .with(httpBasic("testadmin", "testpass123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(despesaBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status", is("PENDENTE")))
                .andExpect(jsonPath("$.categoriaId", is(categoriaId)))
                .andReturn();
        String movId = om.readTree(despRes.getResponse().getContentAsString()).get("id").asText();

        // Efetivar despesa pendente
        mvc.perform(patch("/api/movimentacoes/{id}/efetivar", movId)
                        .param("dataPagamento", "2026-12-11")
                        .with(httpBasic("testadmin", "testpass123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("EFETIVADA")))
                .andExpect(jsonPath("$.dataCaixa", is("2026-12-11")));

        // Editar despesa via PUT (300 -> 450)
        String updateBody = "{" +
                "\"tipo\":\"DESPESA\"," +
                "\"descricao\":\"Supermercado Mensal Editado\"," +
                "\"valor\":450.00," +
                "\"dataCompetencia\":\"2026-12-10\"," +
                "\"dataPagamentoRecebimento\":\"2026-12-11\"," +
                "\"categoriaId\":\"" + categoriaId + "\"," +
                "\"contaId\":\"" + contaId + "\"," +
                "\"formaPagamento\":\"DEBITO\"," +
                "\"observacoes\":\"Compras da casa\"," +
                "\"status\":\"EFETIVADA\"}";
        mvc.perform(put("/api/movimentacoes/{id}", movId)
                        .with(httpBasic("testadmin", "testpass123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.descricao", is("Supermercado Mensal Editado")))
                .andExpect(jsonPath("$.valor", is(450.00)))
                .andExpect(jsonPath("$.observacoes", is("Compras da casa")));

        // Saldo da conta deve ser 2000 + 1500 - 450 = 3050.00
        mvc.perform(get("/api/contas/{id}/saldo", contaId).with(httpBasic("testadmin", "testpass123")))
                .andExpect(status().isOk())
                .andExpect(content().string("3050.00"));

        // Filtrar movimentacoes por busca + categoriaId + contaId
        mvc.perform(get("/api/movimentacoes")
                        .param("busca", "Editado")
                        .param("categoriaId", categoriaId)
                        .param("contaId", contaId)
                        .with(httpBasic("testadmin", "testpass123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is(movId)));

        // 4. Orcamentos: definir limite especifico no mes e consultar resumo (450 / 500 = 90% -> ATENCAO)
        mvc.perform(put("/api/orcamentos")
                        .with(httpBasic("testadmin", "testpass123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"categoriaId\":\"" + categoriaId + "\",\"ano\":2026,\"mes\":12,\"valorLimite\":500.00,\"aplicarComoPadrao\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valorGasto", is(450.00)))
                .andExpect(jsonPath("$.valorRestante", is(50.00)))
                .andExpect(jsonPath("$.status", is("ATENCAO")));

        mvc.perform(get("/api/orcamentos")
                        .param("ano", "2026")
                        .param("mes", "12")
                        .with(httpBasic("testadmin", "testpass123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.categorias[?(@.categoriaId=='" + categoriaId + "')].percentualConsumido", hasItem(90.0)));

        // 5. Reserva (meta de economia) sem pessoaId + deposito + edicao
        MvcResult resRes = mvc.perform(post("/api/reservas")
                        .with(httpBasic("testadmin", "testpass123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Reserva Emergencia\",\"descricao\":\"6 meses de custos\",\"objetivoValor\":1000.00,\"saldoInicial\":0.00}"))
                .andExpect(status().isCreated())
                .andReturn();
        String reservaId = om.readTree(resRes.getResponse().getContentAsString()).get("id").asText();

        mvc.perform(post("/api/reservas/{id}/depositos", reservaId)
                        .with(httpBasic("testadmin", "testpass123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"contaId\":\"" + contaId + "\",\"valor\":250.00,\"data\":\"2026-12-12\",\"observacao\":\"Aporte\"}"))
                .andExpect(status().isCreated());

        mvc.perform(put("/api/reservas/{id}", reservaId)
                        .with(httpBasic("testadmin", "testpass123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Reserva de Emergencia\",\"descricao\":\"Fundo liquido\",\"objetivoValor\":1000.00}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.percentualAtingido", is(25.0)));

        // 6. Cartao sem titularPessoaId -> retorna limiteDisponivel
        mvc.perform(post("/api/cartoes")
                        .with(httpBasic("testadmin", "testpass123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Black Card\",\"instituicao\":\"Banco\",\"limiteTotal\":5000.00,\"diaFechamento\":10,\"diaVencimento\":17}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.limiteDisponivel", is(5000.00)))
                .andExpect(jsonPath("$.faturaAbertaTotal", is(0.00)));

        // 7. Dashboard resumo + evolucao
        MvcResult dashRes = mvc.perform(get("/api/dashboard/resumo")
                        .param("ano", "2026")
                        .param("mes", "12")
                        .with(httpBasic("testadmin", "testpass123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ano", is(2026)))
                .andExpect(jsonPath("$.mes", is(12)))
                .andExpect(jsonPath("$.contas", not(empty())))
                .andExpect(jsonPath("$.cartoes", not(empty())))
                .andExpect(jsonPath("$.reservas", not(empty())))
                .andExpect(jsonPath("$.gastosPorCategoria", not(empty())))
                .andExpect(jsonPath("$.transacoesRecentes", not(empty())))
                .andReturn();
        JsonNode dash = om.readTree(dashRes.getResponse().getContentAsString());
        assertTrue(dash.get("entradasMes").decimalValue().doubleValue() >= 1500.0);
        assertTrue(dash.get("despesasMes").decimalValue().doubleValue() >= 450.0);

        mvc.perform(get("/api/dashboard/evolucao")
                        .param("meses", "6")
                        .param("ano", "2026")
                        .param("mes", "12")
                        .with(httpBasic("testadmin", "testpass123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(6)))
                .andExpect(jsonPath("$[5].competencia", is("2026-12")));
    }
}
