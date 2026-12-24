package br.com.financeiro.config;

import br.com.financeiro.cartao.CartaoCredito;
import br.com.financeiro.cartao.CartaoCreditoService;
import br.com.financeiro.categoria.Categoria;
import br.com.financeiro.categoria.CategoriaRepository;
import br.com.financeiro.common.StatusMovimentacao;
import br.com.financeiro.common.TipoCategoria;
import br.com.financeiro.common.TipoMovimentacao;
import br.com.financeiro.conta.ContaFinanceira;
import br.com.financeiro.conta.ContaFinanceiraRepository;
import br.com.financeiro.conta.ContaFinanceiraService;
import br.com.financeiro.conta.TransferenciaService;
import br.com.financeiro.movimentacao.MovimentacaoService;
import br.com.financeiro.orcamento.OrcamentoService;
import br.com.financeiro.parcelamento.ParcelamentoService;
import br.com.financeiro.perfil.PerfilPrincipalService;
import br.com.financeiro.pessoa.Pessoa;
import br.com.financeiro.reserva.ReservaFinanceiraService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class DemoDataSeeder implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(DemoDataSeeder.class);

    private final boolean seedEnabled;
    private final PerfilPrincipalService perfilService;
    private final ContaFinanceiraRepository contaRepo;
    private final ContaFinanceiraService contaService;
    private final CategoriaRepository categoriaRepo;
    private final MovimentacaoService movService;
    private final OrcamentoService orcamentoService;
    private final ReservaFinanceiraService reservaService;
    private final CartaoCreditoService cartaoService;
    private final ParcelamentoService parcelamentoService;
    private final TransferenciaService transferenciaService;

    public DemoDataSeeder(@Value("${app.seed.enabled:false}") boolean seedEnabled,
                          PerfilPrincipalService perfilService,
                          ContaFinanceiraRepository contaRepo,
                          ContaFinanceiraService contaService,
                          CategoriaRepository categoriaRepo,
                          MovimentacaoService movService,
                          OrcamentoService orcamentoService,
                          ReservaFinanceiraService reservaService,
                          CartaoCreditoService cartaoService,
                          ParcelamentoService parcelamentoService,
                          TransferenciaService transferenciaService) {
        this.seedEnabled = seedEnabled;
        this.perfilService = perfilService;
        this.contaRepo = contaRepo;
        this.contaService = contaService;
        this.categoriaRepo = categoriaRepo;
        this.movService = movService;
        this.orcamentoService = orcamentoService;
        this.reservaService = reservaService;
        this.cartaoService = cartaoService;
        this.parcelamentoService = parcelamentoService;
        this.transferenciaService = transferenciaService;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!seedEnabled) return;
        boolean populado = popularSeVazio();
        if (populado) {
            log.info("Banco de dados populado com dados financeiros realistas dos últimos 6 meses.");
        }
    }

    @Transactional
    public boolean popularSeVazio() {
        if (contaRepo.count() > 0) {
            return false;
        }

        Pessoa titular = perfilService.atualizarTitular(
                "Guilherme Mendes",
                "Guilherme",
                "(11) 98765-4321",
                "Conta pessoal principal de gestão financeira"
        );
        String pid = titular.getId();

        YearMonth atual = YearMonth.now();
        LocalDate dataRefContas = atual.minusMonths(6).atDay(1);

        // 1. Contas bancárias e carteiras
        ContaFinanceira itau = contaService.criar("Itaú Personnalité", "CORRENTE", "Itaú", pid, null,
                new BigDecimal("8500.00"), dataRefContas, false);
        ContaFinanceira nubank = contaService.criar("Nubank Principal", "DIGITAL", "Nubank", pid, null,
                new BigDecimal("4200.00"), dataRefContas, false);
        ContaFinanceira xp = contaService.criar("XP Investimentos", "INVESTIMENTO", "XP", pid, null,
                new BigDecimal("12000.00"), dataRefContas, false);
        ContaFinanceira carteira = contaService.criar("Carteira", "DINHEIRO", null, pid, null,
                new BigDecimal("450.00"), dataRefContas, false);

        // Mapa de categorias padrão
        Map<String, String> catDesp = new HashMap<>();
        Map<String, String> catEnt = new HashMap<>();
        List<Categoria> todasCats = categoriaRepo.findByParentIsNullOrderByTipoAscNomeAsc();
        for (Categoria c : todasCats) {
            if (c.getTipo() == TipoCategoria.DESPESA) catDesp.put(c.getNome(), c.getId());
            else catEnt.put(c.getNome(), c.getId());
        }

        String cSalario = catEnt.get("Salário");
        String cRendaExtra = catEnt.get("Renda extra");
        String cOutrasRec = catEnt.get("Outras receitas");

        String cMercado = catDesp.get("Alimentação e supermercado");
        String cRestaurante = catDesp.get("Restaurantes e lanches");
        String cMoradia = catDesp.get("Moradia");
        String cEnergia = catDesp.get("Água, energia e gás");
        String cInternet = catDesp.get("Internet e telefonia");
        String cSaude = catDesp.get("Saúde e farmácia");
        String cTransporte = catDesp.get("Transporte e combustível");
        String cLazer = catDesp.get("Lazer e entretenimento");
        String cEducacao = catDesp.get("Educação");
        String cAssinaturas = catDesp.get("Assinaturas");
        String cCompras = catDesp.get("Compras diversas");

        // 2. Orçamentos mensais padrão + mês atual
        definirOrcamentoSeguro(cMoradia, atual, "2400.00");
        definirOrcamentoSeguro(cMercado, atual, "1400.00");
        definirOrcamentoSeguro(cRestaurante, atual, "600.00");
        definirOrcamentoSeguro(cTransporte, atual, "650.00");
        definirOrcamentoSeguro(cLazer, atual, "500.00");
        definirOrcamentoSeguro(cEnergia, atual, "450.00");
        definirOrcamentoSeguro(cSaude, atual, "450.00");
        definirOrcamentoSeguro(cEducacao, atual, "400.00");
        definirOrcamentoSeguro(cAssinaturas, atual, "250.00");
        definirOrcamentoSeguro(cInternet, atual, "220.00");

        // 3. Movimentações dos últimos 6 meses (5 meses anteriores + mês atual)
        BigDecimal[] extras = {
                new BigDecimal("1400.00"), new BigDecimal("2150.00"), new BigDecimal("1200.00"),
                new BigDecimal("2800.00"), new BigDecimal("1850.00"), new BigDecimal("2350.00")
        };
        BigDecimal[] rendimentos = {
                new BigDecimal("310.50"), new BigDecimal("342.80"), new BigDecimal("368.10"),
                new BigDecimal("405.00"), new BigDecimal("438.90"), new BigDecimal("476.40")
        };
        BigDecimal[] mercados1 = {
                new BigDecimal("610.40"), new BigDecimal("580.20"), new BigDecimal("690.00"),
                new BigDecimal("640.80"), new BigDecimal("625.50"), new BigDecimal("742.90")
        };
        BigDecimal[] mercados2 = {
                new BigDecimal("520.10"), new BigDecimal("595.40"), new BigDecimal("480.90"),
                new BigDecimal("560.30"), new BigDecimal("510.00"), new BigDecimal("538.60")
        };
        BigDecimal[] restaurantes = {
                new BigDecimal("440.00"), new BigDecimal("510.50"), new BigDecimal("395.00"),
                new BigDecimal("620.00"), new BigDecimal("475.80"), new BigDecimal("665.00")
        };
        BigDecimal[] transportes = {
                new BigDecimal("480.00"), new BigDecimal("520.00"), new BigDecimal("445.00"),
                new BigDecimal("590.00"), new BigDecimal("510.00"), new BigDecimal("548.40")
        };
        BigDecimal[] lazeres = {
                new BigDecimal("320.00"), new BigDecimal("410.00"), new BigDecimal("265.00"),
                new BigDecimal("490.00"), new BigDecimal("380.00"), new BigDecimal("435.00")
        };
        BigDecimal[] energias = {
                new BigDecimal("345.20"), new BigDecimal("362.10"), new BigDecimal("388.40"),
                new BigDecimal("372.00"), new BigDecimal("394.60"), new BigDecimal("412.80")
        };

        for (int idx = 0; idx < 6; idx++) {
            YearMonth ym = atual.minusMonths(5 - idx);
            boolean mesAtual = (idx == 5);

            // Receitas do mês
            mov(TipoMovimentacao.ENTRADA, "Salário Mensal", new BigDecimal("9800.00"),
                    dataSegura(ym, 5), cSalario, pid, itau.getId(), "TRANSFERENCIA", "Crédito folha de pagamento", StatusMovimentacao.EFETIVADA);
            mov(TipoMovimentacao.ENTRADA, "Consultoria & Projeto Freelance", extras[idx],
                    dataSegura(ym, 14), cRendaExtra, pid, nubank.getId(), "PIX", "Projeto de tecnologia", StatusMovimentacao.EFETIVADA);
            mov(TipoMovimentacao.ENTRADA, "Dividendos & Renda Fixa", rendimentos[idx],
                    dataSegura(ym, 18), cOutrasRec, pid, xp.getId(), "TRANSFERENCIA", "Proventos mensais", StatusMovimentacao.EFETIVADA);

            // Transferências mensais de organização entre contas
            transferenciaService.transferir(itau.getId(), nubank.getId(), new BigDecimal("2000.00"),
                    dataSegura(ym, 6), "Provisão mensal para gastos do dia a dia");
            transferenciaService.transferir(itau.getId(), carteira.getId(), new BigDecimal("450.00"),
                    dataSegura(ym, 6), "Saque para despesas em espécie");
            transferenciaService.transferir(itau.getId(), xp.getId(), new BigDecimal("1500.00"),
                    dataSegura(ym, 8), "Aporte mensal para investimentos");

            // Despesas fixas e variáveis
            mov(TipoMovimentacao.DESPESA, "Aluguel e Condomínio", new BigDecimal("2250.00"),
                    dataSegura(ym, 6), cMoradia, pid, itau.getId(), "BOLETO", "Apartamento principal", StatusMovimentacao.EFETIVADA);
            mov(TipoMovimentacao.DESPESA, "Supermercado Pão de Açúcar", mercados1[idx],
                    dataSegura(ym, 7), cMercado, pid, nubank.getId(), "DEBITO", "Compras da quinzena", StatusMovimentacao.EFETIVADA);
            mov(TipoMovimentacao.DESPESA, "Hortifruti e Atacadão", mercados2[idx],
                    dataSegura(ym, 19), cMercado, pid, nubank.getId(), "PIX", "Reposição mensal", StatusMovimentacao.EFETIVADA);
            mov(TipoMovimentacao.DESPESA, "Energia Elétrica e Água", energias[idx],
                    dataSegura(ym, 10), cEnergia, pid, itau.getId(), "BOLETO", "Contas de consumo", StatusMovimentacao.EFETIVADA);
            mov(TipoMovimentacao.DESPESA, "Internet Fibra + Plano Móvel", new BigDecimal("199.90"),
                    dataSegura(ym, 11), cInternet, pid, nubank.getId(), "DEBITO", "Vivo Fibra e 5G", StatusMovimentacao.EFETIVADA);
            mov(TipoMovimentacao.DESPESA, "Restaurantes e Delivery", restaurantes[idx],
                    dataSegura(ym, 13), cRestaurante, pid, nubank.getId(), "PIX", "Almoços e jantares", StatusMovimentacao.EFETIVADA);
            mov(TipoMovimentacao.DESPESA, "Combustível e Uber", transportes[idx],
                    dataSegura(ym, 15), cTransporte, pid, nubank.getId(), "DEBITO", "Deslocamentos do mês", StatusMovimentacao.EFETIVADA);
            mov(TipoMovimentacao.DESPESA, "Streaming, Cloud e Spotify", new BigDecimal("214.70"),
                    dataSegura(ym, 12), cAssinaturas, pid, nubank.getId(), "CREDITO", "Assinaturas recorrentes", StatusMovimentacao.EFETIVADA);
            mov(TipoMovimentacao.DESPESA, "Academia e Farmácia", new BigDecimal("319.90"),
                    dataSegura(ym, 9), cSaude, pid, itau.getId(), "DEBITO", "Plano academia e cuidados", StatusMovimentacao.EFETIVADA);
            mov(TipoMovimentacao.DESPESA, "Cinema, Eventos e Lazer", lazeres[idx],
                    dataSegura(ym, 20), cLazer, pid, carteira.getId(), "DINHEIRO", "Finais de semana", StatusMovimentacao.EFETIVADA);
            mov(TipoMovimentacao.DESPESA, "Plataforma de Cursos & Livros", new BigDecimal("289.00"),
                    dataSegura(ym, 16), cEducacao, pid, nubank.getId(), "PIX", "Formação contínua", StatusMovimentacao.EFETIVADA);

            if (mesAtual) {
                mov(TipoMovimentacao.DESPESA, "Presentes e Compras Casa", new BigDecimal("340.00"),
                        dataSegura(ym, 21), cCompras, pid, nubank.getId(), "PIX", "Itens para escritório", StatusMovimentacao.EFETIVADA);
                // Lançamentos pendentes para conciliação no mês atual
                mov(TipoMovimentacao.DESPESA, "Seguro Residencial Mensal", new BigDecimal("148.50"),
                        dataSegura(ym, 27), cMoradia, pid, itau.getId(), "BOLETO", "A vencer", StatusMovimentacao.PENDENTE);
                mov(TipoMovimentacao.ENTRADA, "Reembolso Consultoria Técnica", new BigDecimal("620.00"),
                        dataSegura(ym, 28), cRendaExtra, pid, nubank.getId(), "PIX", "Previsto para fim do mês", StatusMovimentacao.PENDENTE);
            }
        }

        // 4. Metas de economia (Reservas) com aportes
        var resEmergencia = reservaService.criar("Reserva de Emergência", "6 meses de custo de vida em liquidez diária",
                pid, null, new BigDecimal("30000.00"), new BigDecimal("16500.00"));
        reservaService.depositar(resEmergencia.getId(), itau.getId(), new BigDecimal("2000.00"),
                dataSegura(atual, 7), "Aporte mensal emergência");

        var resViagem = reservaService.criar("Viagem Europa 2027", "Passagens, hospedagem e câmbio",
                pid, null, new BigDecimal("15000.00"), new BigDecimal("5200.00"));
        reservaService.depositar(resViagem.getId(), nubank.getId(), new BigDecimal("1000.00"),
                dataSegura(atual, 14), "Aporte férias");

        var resCarro = reservaService.criar("Troca de Carro", "Entrada para upgrade do veículo",
                pid, null, new BigDecimal("40000.00"), new BigDecimal("10400.00"));
        reservaService.depositar(resCarro.getId(), xp.getId(), new BigDecimal("1000.00"),
                dataSegura(atual, 18), "Reserva patrimônio");

        // 6. Cartões de crédito + compras parceladas (para faturas em aberto)
        CartaoCredito cardNu = cartaoService.cadastrar("Nubank Ultravioleta", "Nubank", pid,
                new BigDecimal("12000.00"), 8, 15);
        CartaoCredito cardItau = cartaoService.cadastrar("Itaú Black", "Itaú", pid,
                new BigDecimal("18000.00"), 18, 25);

        parcelamentoService.criar("Monitor Ultrawide 34\"", new BigDecimal("3600.00"), 6,
                dataSegura(atual.minusMonths(1), 12), dataSegura(atual, 1), pid, null, cardNu.getId(), cCompras, null);
        parcelamentoService.criar("Passagem Aérea Nacional", new BigDecimal("2400.00"), 4,
                dataSegura(atual, 4), dataSegura(atual, 1), pid, null, cardItau.getId(), cLazer, null);

        return true;
    }

    private void definirOrcamentoSeguro(String categoriaId, YearMonth ym, String valor) {
        if (categoriaId == null) return;
        orcamentoService.definir(categoriaId, ym.getYear(), ym.getMonthValue(), new BigDecimal(valor), true);
    }

    private void mov(TipoMovimentacao tipo, String desc, BigDecimal valor, LocalDate data,
                     String categoriaId, String pessoaId, String contaId, String forma, String obs, StatusMovimentacao status) {
        LocalDate dataPg = status == StatusMovimentacao.EFETIVADA ? data : null;
        movService.registrar(tipo, desc, valor, data, dataPg, categoriaId, null,
                pessoaId, contaId, null, forma, obs, status, null, null);
    }

    private LocalDate dataSegura(YearMonth ym, int dia) {
        return ym.atDay(Math.min(dia, ym.lengthOfMonth()));
    }
}
