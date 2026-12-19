package br.com.financeiro.cli;

import br.com.financeiro.auditoria.AuditoriaService;
import br.com.financeiro.backup.BackupService;
import br.com.financeiro.cartao.CartaoCredito;
import br.com.financeiro.cartao.CartaoCreditoService;
import br.com.financeiro.cartao.FaturaCartao;
import br.com.financeiro.categoria.Categoria;
import br.com.financeiro.categoria.CategoriaService;
import br.com.financeiro.common.Money;
import br.com.financeiro.common.StatusMovimentacao;
import br.com.financeiro.common.TipoCategoria;
import br.com.financeiro.common.TipoMovimentacao;
import br.com.financeiro.config.AppProperties;
import br.com.financeiro.conta.ContaFinanceira;
import br.com.financeiro.conta.ContaFinanceiraService;
import br.com.financeiro.conta.TransferenciaService;
import br.com.financeiro.divida.Divida;
import br.com.financeiro.divida.DividaService;
import br.com.financeiro.familia.GrupoFamiliarService;
import br.com.financeiro.movimentacao.Movimentacao;
import br.com.financeiro.movimentacao.MovimentacaoService;
import br.com.financeiro.parcelamento.Parcela;
import br.com.financeiro.parcelamento.ParcelamentoService;
import br.com.financeiro.pessoa.Pessoa;
import br.com.financeiro.pessoa.PessoaService;
import br.com.financeiro.recorrencia.ContaRecorrente;
import br.com.financeiro.recorrencia.RecorrenciaService;
import br.com.financeiro.relatorio.DashboardService;
import br.com.financeiro.relatorio.RelatorioService;
import br.com.financeiro.reserva.ReservaFinanceiraService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Component
public class MainMenu implements CommandLineRunner {
    private final ConsoleIO io = new ConsoleIO();
    private final PessoaService pessoaService;
    private final GrupoFamiliarService grupoService;
    private final ContaFinanceiraService contaService;
    private final CategoriaService categoriaService;
    private final MovimentacaoService movimentacaoService;
    private final TransferenciaService transferenciaService;
    private final ReservaFinanceiraService reservaService;
    private final CartaoCreditoService cartaoService;
    private final ParcelamentoService parcelamentoService;
    private final RecorrenciaService recorrenciaService;
    private final DividaService dividaService;
    private final DashboardService dashboardService;
    private final RelatorioService relatorioService;
    private final AuditoriaService auditoriaService;
    private final BackupService backupService;
    private final AppProperties props;

    public MainMenu(PessoaService pessoaService, GrupoFamiliarService grupoService, ContaFinanceiraService contaService, CategoriaService categoriaService,
                    MovimentacaoService movimentacaoService, TransferenciaService transferenciaService, ReservaFinanceiraService reservaService,
                    CartaoCreditoService cartaoService, ParcelamentoService parcelamentoService, RecorrenciaService recorrenciaService,
                    DividaService dividaService, DashboardService dashboardService, RelatorioService relatorioService,
                    AuditoriaService auditoriaService, BackupService backupService, AppProperties props) {
        this.pessoaService = pessoaService; this.grupoService = grupoService; this.contaService = contaService; this.categoriaService = categoriaService;
        this.movimentacaoService = movimentacaoService; this.transferenciaService = transferenciaService; this.reservaService = reservaService;
        this.cartaoService = cartaoService; this.parcelamentoService = parcelamentoService; this.recorrenciaService = recorrenciaService;
        this.dividaService = dividaService; this.dashboardService = dashboardService; this.relatorioService = relatorioService;
        this.auditoriaService = auditoriaService; this.backupService = backupService; this.props = props;
    }

    @Override
    public void run(String... args) {
        if (args != null) {
            for (String a : args) {
                if ("--no-cli".equalsIgnoreCase(a) || "--test-mode".equalsIgnoreCase(a)) return;
            }
        }
        loop();
    }

    private void loop() {
        while (true) {
            io.println("");
            io.println("========================================");
            io.println("       SISTEMA FINANCEIRO FAMILIAR     ");
            io.println("========================================");
            io.println("1.  Dashboard");
            io.println("2.  Pessoas");
            io.println("3.  Grupos familiares");
            io.println("4.  Contas e carteiras");
            io.println("5.  Entradas e despesas");
            io.println("6.  Categorias");
            io.println("7.  Contas recorrentes");
            io.println("8.  Cartoes e faturas");
            io.println("9.  Compras parceladas");
            io.println("10. Reservas financeiras");
            io.println("11. Dividas e emprestimos");
            io.println("12. Relatorios");
            io.println("13. Historico e auditoria");
            io.println("14. Backup e restauracao");
            io.println("15. Configuracoes");
            io.println("0.  Sair");
            io.println("");
            String op = io.ask("Escolha uma opcao: ");
            try {
                switch (op) {
                    case "1" -> menuDashboard();
                    case "2" -> menuPessoas();
                    case "3" -> menuGrupos();
                    case "4" -> menuContas();
                    case "5" -> menuMovimentacoes();
                    case "6" -> menuCategorias();
                    case "7" -> menuRecorrencias();
                    case "8" -> menuCartoes();
                    case "9" -> menuParcelamentos();
                    case "10" -> menuReservas();
                    case "11" -> menuDividas();
                    case "12" -> menuRelatorios();
                    case "13" -> menuAuditoria();
                    case "14" -> menuBackup();
                    case "15" -> menuConfiguracoes();
                    case "0" -> { io.println("Encerrando. Ate logo."); return; }
                    default -> io.error("Opcao invalida.");
                }
            } catch (Exception e) {
                io.error(e.getMessage() == null ? e.toString() : e.getMessage());
                io.pause();
            }
        }
    }

    private void menuDashboard() {
        io.title("Dashboard");
        String mesStr = io.askOptional("Mes/Ano (MM/yyyy, vazio = atual): ");
        YearMonth mes = mesStr.isBlank() ? YearMonth.now() : YearMonth.parse(mesStr.trim(), DateTimeFormatter.ofPattern("MM/yyyy"));
        String pessoaId = io.askOptional("Filtrar por ID pessoa (vazio = geral): ");
        String grupoId = io.askOptional("Filtrar por ID grupo (vazio = geral): ");
        String caixa = io.askOptional("Visao por caixa? (S/N, padrao N=competencia): ");
        boolean porCaixa = caixa.equalsIgnoreCase("S");
        DashboardService.Resumo r = dashboardService.resumoMensal(mes, blank(pessoaId), blank(grupoId), porCaixa);
        io.println("Mes: " + mes + " | Visao: " + (porCaixa ? "CAIXA" : "COMPETENCIA"));
        io.println("Entradas do mes:           " + Money.fmt(r.entradasMes));
        io.println("Despesas do mes:           " + Money.fmt(r.despesasMes));
        io.println("Resultado mensal:          " + Money.fmt(r.resultadoMes));
        io.println("Saldo disponivel (contas): " + Money.fmt(r.saldoContas));
        io.println("Total em reservas:         " + Money.fmt(r.totalReservas));
        io.println("Dividas a pagar:           " + Money.fmt(r.dividasPagar));
        io.println("Valores a receber:         " + Money.fmt(r.valoresReceber));
        io.println("Faturas abertas:           " + Money.fmt(r.faturasAbertas));
        io.println("Parcelas futuras:          " + Money.fmt(r.parcelasFuturas));
        io.println("Recorrencias prox. 15d:    " + r.recorrenciasProximas);
        io.info("Nota: saldos de contas e reservas sao exibidos separadamente (sem duplicidade).");
        io.pause();
    }

    private void menuPessoas() {
        while (true) {
            io.title("Pessoas");
            io.println("1. Cadastrar  2. Listar  3. Pesquisar  4. Editar  5. Desativar  6. Reativar  0. Voltar");
            String op = io.ask("Opcao: ");
            switch (op) {
                case "1" -> {
                    String nome = io.ask("Nome completo: ");
                    var p = pessoaService.cadastrar(nome, io.askOptional("Apelido (opcional): "), io.askOptional("Telefone (opcional): "), io.askOptional("Observacoes (opcional): "));
                    io.success("Pessoa cadastrada. ID: " + p.getId());
                }
                case "2" -> imprimirPessoas(pessoaService.listarTodas());
                case "3" -> imprimirPessoas(pessoaService.pesquisarPorNome(io.ask("Nome para pesquisa: ")));
                case "4" -> {
                    String id = io.ask("ID da pessoa: ");
                    Pessoa p = pessoaService.buscarPorId(id);
                    String nome = io.askOptional("Novo nome ("+p.getNome()+", vazio mantem): ");
                    String apelido = io.askOptional("Apelido ("+nvl(p.getApelido())+", vazio mantem): ");
                    String tel = io.askOptional("Telefone ("+nvl(p.getTelefone())+", vazio mantem): ");
                    String obs = io.askOptional("Observacoes (vazio mantem): ");
                    pessoaService.atualizar(id, nome.isBlank()?p.getNome():nome, apelido.isBlank()?p.getApelido():apelido, tel.isBlank()?p.getTelefone():tel, obs.isBlank()?p.getObservacoes():obs);
                    io.success("Pessoa atualizada.");
                }
                case "5" -> { String id = io.ask("ID da pessoa: "); if (io.confirm("Confirmar desativacao?")) { pessoaService.desativar(id); io.success("Pessoa desativada (historico preservado)."); } }
                case "6" -> { String id = io.ask("ID da pessoa: "); pessoaService.reativar(id); io.success("Pessoa reativada."); }
                case "0" -> { return; }
                default -> io.error("Opcao invalida.");
            }
        }
    }
    private void imprimirPessoas(List<Pessoa> list) {
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[]{"ID","Nome","Apelido","Ativo"});
        for (var p : list) rows.add(new String[]{p.getId(), p.getNome(), nvl(p.getApelido()), p.isAtivo()?"Sim":"Nao"});
        io.printTable(rows);
    }

    private void menuGrupos() {
        while (true) {
            io.title("Grupos familiares");
            io.println("1. Criar  2. Listar  3. Editar  4. Arquivar  5. Adicionar membro  6. Remover membro  7. Ver membros  0. Voltar");
            String op = io.ask("Opcao: ");
            switch (op) {
                case "1" -> { var g = grupoService.criar(io.ask("Nome do grupo: "), io.askOptional("Descricao: ")); io.success("Grupo criado. ID: " + g.getId()); }
                case "2" -> {
                    List<String[]> rows = new ArrayList<>(); rows.add(new String[]{"ID","Nome","Ativo"});
                    for (var g : grupoService.listar()) rows.add(new String[]{g.getId(), g.getNome(), g.isAtivo()?"Sim":"Nao"});
                    io.printTable(rows);
                }
                case "3" -> { String id=io.ask("ID grupo: "); var g=grupoService.buscar(id); String nome=io.askOptional("Nome ("+g.getNome()+"): "); String desc=io.askOptional("Descricao: "); grupoService.atualizar(id, nome.isBlank()?g.getNome():nome, desc.isBlank()?g.getDescricao():desc); io.success("Atualizado."); }
                case "4" -> { String id=io.ask("ID grupo: "); if(io.confirm("Arquivar grupo?")){ grupoService.arquivar(id); io.success("Grupo arquivado."); } }
                case "5" -> { String gid=io.ask("ID grupo: "); imprimirPessoas(pessoaService.listarAtivas()); String pid=io.ask("ID pessoa: "); grupoService.adicionarMembro(gid,pid); io.success("Membro adicionado."); }
                case "6" -> { String gid=io.ask("ID grupo: "); String pid=io.ask("ID pessoa: "); grupoService.removerMembro(gid,pid); io.success("Membro removido (historico preservado)."); }
                case "7" -> { String gid=io.ask("ID grupo: "); var ms = grupoService.listarMembros(gid); List<String[]> rows=new ArrayList<>(); rows.add(new String[]{"Pessoa ID","Nome","Desde"}); for (var m: ms) rows.add(new String[]{m.getPessoa().getId(), m.getPessoa().getNome(), Money.fmtDate(m.getDataEntrada())}); io.printTable(rows); }
                case "0" -> { return; }
                default -> io.error("Opcao invalida.");
            }
        }
    }
    private void menuContas() {
        while (true) {
            io.title("Contas e carteiras");
            io.println("1. Cadastrar  2. Listar  3. Consultar saldo  4. Transferir  5. Historico transferencias  0. Voltar");
            String op = io.ask("Opcao: ");
            switch (op) {
                case "1" -> {
                    String nome = io.ask("Nome: ");
                    String tipo = io.ask("Tipo (CORRENTE/POUPANCA/DIGITAL/DINHEIRO/OUTRA): ");
                    String inst = io.askOptional("Instituicao (opcional): ");
                    String pessoaId = io.askOptional("ID pessoa proprietaria (vazio se grupo): ");
                    String grupoId = io.askOptional("ID grupo proprietario (vazio se pessoa): ");
                    var saldo = io.askMoney("Saldo inicial (ex: 1500,00): ");
                    var dataRef = io.askDate("Data referencia saldo");
                    boolean neg = io.confirm("Permite saldo negativo?");
                    var c = contaService.criar(nome,tipo,inst,blank(pessoaId),blank(grupoId),saldo,dataRef,neg);
                    io.success("Conta criada. ID: " + c.getId());
                }
                case "2" -> {
                    List<String[]> rows=new ArrayList<>();
                    rows.add(new String[]{"ID","Nome","Tipo","Instituicao","Proprietario","Tipo dono","Saldo atual","Situacao"});
                    for (var c: contaService.listarResumos()) {
                        rows.add(new String[]{c.getId(), c.getNome(), c.getTipo(), nvl(c.getInstituicao()), c.getProprietario(),
                                c.getProprietarioTipo(), Money.fmt(c.getSaldoAtual()), c.isAtiva()?"Ativa":"Inativa"});
                    }
                    io.printTable(rows);
                }
                case "3" -> {
                    String id=io.ask("ID da conta: ");
                    var c = contaService.buscarResumo(id);
                    io.println("Conta: " + c.getNome());
                    io.println("Tipo: " + c.getTipo());
                    io.println("Instituicao: " + nvl(c.getInstituicao()));
                    io.println("Proprietario: " + c.getProprietario() + " (" + c.getProprietarioTipo() + ")");
                    io.println("Saldo inicial: " + Money.fmt(c.getSaldoInicial()) + " (ref. " + Money.fmtDate(c.getDataReferenciaSaldo()) + ")");
                    io.println("Saldo atual: " + Money.fmt(c.getSaldoAtual()));
                    io.println("Situacao: " + (c.isAtiva() ? "Ativa" : "Inativa"));
                }
                case "4" -> {
                    String origem=io.ask("ID conta origem: "); String destino=io.ask("ID conta destino: ");
                    var valor=io.askMoney("Valor: "); var data=io.askDate("Data");
                    String obs=io.askOptional("Observacao: ");
                    transferenciaService.transferir(origem,destino,valor,data,obs);
                    io.success("Transferencia realizada (nao e receita/despesa).");
                }
                case "5" -> {
                    String id=io.ask("ID da conta: ");
                    var list=transferenciaService.listarPorConta(id);
                    List<String[]> rows=new ArrayList<>();
                    rows.add(new String[]{"Data","Origem","Destino","Valor","Obs","Status"});
                    for (var t:list) rows.add(new String[]{Money.fmtDate(t.getDataTransferencia()), t.getContaOrigemNome(), t.getContaDestinoNome(), Money.fmt(t.getValor()), nvl(t.getObservacao()), t.getStatus()});
                    io.printTable(rows);
                }
                case "0" -> { return; }
                default -> io.error("Opcao invalida.");
            }
        }
    }

    private void menuCategorias() {
        while (true) {
            io.title("Categorias");
            io.println("1. Listar  2. Criar  3. Criar subcategoria  4. Desativar  0. Voltar");
            String op = io.ask("Opcao: ");
            switch (op) {
                case "1" -> {
                    List<String[]> rows=new ArrayList<>(); rows.add(new String[]{"ID","Nome","Tipo","Pai","Ativa"});
                    for (Categoria c: categoriaService.listarRaizes()) {
                        rows.add(new String[]{c.getId(), c.getNome(), c.getTipo().name(), "-", c.isAtiva()?"Sim":"Nao"});
                        for (Categoria s: categoriaService.listarSubcategorias(c.getId())) {
                            rows.add(new String[]{s.getId(), "  - "+s.getNome(), s.getTipo().name(), c.getNome(), s.isAtiva()?"Sim":"Nao"});
                        }
                    }
                    io.printTable(rows);
                }
                case "2" -> {
                    String nome = io.ask("Nome: ");
                    String tipo = io.ask("Tipo (ENTRADA/DESPESA): ");
                    Categoria c = categoriaService.criar(nome, TipoCategoria.valueOf(tipo.trim().toUpperCase()), null);
                    io.success("Categoria criada. ID: " + c.getId());
                }
                case "3" -> {
                    String parentId = io.ask("ID categoria pai: ");
                    String nome = io.ask("Nome subcategoria: ");
                    Categoria pai = categoriaService.buscar(parentId);
                    Categoria c = categoriaService.criar(nome, pai.getTipo(), parentId);
                    io.success("Subcategoria criada. ID: " + c.getId());
                }
                case "4" -> { String id = io.ask("ID categoria: "); categoriaService.desativar(id); io.success("Categoria desativada."); }
                case "0" -> { return; }
                default -> io.error("Opcao invalida.");
            }
        }
    }

    private void menuMovimentacoes() {
        while (true) {
            io.title("Entradas e despesas");
            io.println("1. Registrar entrada  2. Registrar despesa  3. Listar recentes  4. Filtrar  5. Detalhar/Rateio  6. Cancelar  7. Registrar acerto  0. Voltar");
            String op = io.ask("Opcao: ");
            switch (op) {
                case "1" -> registrarMov(TipoMovimentacao.ENTRADA);
                case "2" -> registrarMov(TipoMovimentacao.DESPESA);
                case "3" -> listarMovs(movimentacaoService.listarRecentes());
                case "4" -> {
                    String pessoaId = io.askOptional("ID pessoa (vazio=qualquer): ");
                    String grupoId = io.askOptional("ID grupo (vazio=qualquer): ");
                    String tipo = io.askOptional("Tipo ENTRADA/DESPESA (vazio=ambos): ");
                    LocalDate ini = io.askDate("Inicio");
                    LocalDate fim = io.askDate("Fim");
                    TipoMovimentacao t = tipo.isBlank()?null:TipoMovimentacao.valueOf(tipo.trim().toUpperCase());
                    listarMovs(movimentacaoService.filtrar(blank(pessoaId), blank(grupoId), t, ini, fim));
                }
                case "5" -> {
                    String id = io.ask("ID movimentacao: ");
                    var m = movimentacaoService.buscarResumo(id);
                    io.println("Descricao: " + m.descricao);
                    io.println("Tipo: " + m.tipo + " | Valor: " + Money.fmt(m.valor) + " | Status: " + m.status);
                    io.println("Pessoa: " + m.pessoaNome + " | Conta: " + m.contaNome);
                    io.println("Categoria: " + m.categoriaNome);
                    io.println("Competencia: " + Money.fmtDate(m.dataCompetencia) + " | Caixa: " + Money.fmtDate(m.dataCaixa));
                    var parts = movimentacaoService.listarParticipacoes(id);
                    if (!parts.isEmpty()) {
                        List<String[]> rows=new ArrayList<>(); rows.add(new String[]{"Pessoa","Responsabilidade","Pago","Saldo"});
                        for (var p: parts) rows.add(new String[]{p.pessoaNome, Money.fmt(p.valorResponsabilidade), Money.fmt(p.valorPago), Money.fmt(p.valorResponsabilidade.subtract(p.valorPago))});
                        io.println("Rateio:");
                        io.printTable(rows);
                    }
                    var acertos = movimentacaoService.listarAcertos(id);
                    if (!acertos.isEmpty()) {
                        List<String[]> rows=new ArrayList<>(); rows.add(new String[]{"De","Para","Valor","Data","Obs"});
                        for (var a: acertos) rows.add(new String[]{a.dePessoa, a.paraPessoa, Money.fmt(a.valor), Money.fmtDate(a.data), nvl(a.observacao)});
                        io.println("Acertos:");
                        io.printTable(rows);
                    }
                }
                case "6" -> { String id = io.ask("ID movimentacao: "); String just = io.askOptional("Justificativa: "); if (io.confirm("Confirmar cancelamento?")) { movimentacaoService.cancelar(id, just); io.success("Movimentacao cancelada (historico preservado)."); } }
                case "7" -> {
                    String movId = io.askOptional("ID movimentacao relacionada (vazio se avulso): ");
                    String de = io.ask("ID pessoa que pagou/deve acertar (de): ");
                    String para = io.ask("ID pessoa que recebeu (para): ");
                    BigDecimal valor = io.askMoney("Valor do acerto: ");
                    LocalDate data = io.askDate("Data");
                    movimentacaoService.registrarAcerto(blank(movId), de, para, valor, data, io.askOptional("Obs: "));
                    io.success("Acerto registrado (sem duplicar despesa).");
                }
                case "0" -> { return; }
                default -> io.error("Opcao invalida.");
            }
        }
    }

    private void registrarMov(TipoMovimentacao tipo) {
        imprimirPessoas(pessoaService.listarAtivas());
        String pessoaId = io.ask("ID pessoa: ");
        String desc = io.ask("Descricao: ");
        BigDecimal valor = io.askMoney("Valor: ");
        LocalDate comp = io.askDate("Data competencia");
        LocalDate pag = io.askDateOptional("Data pagamento/recebimento");
        listarCategorias(tipo == TipoMovimentacao.ENTRADA ? TipoCategoria.ENTRADA : TipoCategoria.DESPESA);
        String catId = io.askOptional("ID categoria (vazio=sem): ");
        String subId = io.askOptional("ID subcategoria (vazio=sem): ");
        listarContas();
        String contaId = io.askOptional("ID conta (vazio=sem): ");
        String grupoId = io.askOptional("ID grupo familiar (vazio=sem): ");
        String forma = io.askOptional("Forma pagamento: ");
        String obs = io.askOptional("Observacoes: ");
        String st = io.askOptional("Status (EFETIVADA/PENDENTE, padrao EFETIVADA): ");
        StatusMovimentacao status = st.isBlank() ? StatusMovimentacao.EFETIVADA : StatusMovimentacao.valueOf(st.trim().toUpperCase());
        List<MovimentacaoService.RateioItem> rateios = null;
        String modo = null;
        if (tipo == TipoMovimentacao.DESPESA && io.confirm("Despesa compartilhada (rateio)?")) {
            modo = io.ask("Modo rateio (IGUAL/PERCENTUAL/MANUAL): ").trim().toUpperCase();
            rateios = new ArrayList<>();
            while (true) {
                String pid = io.ask("ID pessoa participante (vazio para terminar): ");
                if (pid.isBlank()) break;
                MovimentacaoService.RateioItem r = new MovimentacaoService.RateioItem();
                r.pessoaId = pid.trim();
                if ("PERCENTUAL".equals(modo)) r.percentual = new BigDecimal(io.ask("Percentual (ex 33.33): ").replace(",", "."));
                else if ("MANUAL".equals(modo)) r.valor = io.askMoney("Valor responsabilidade: ");
                rateios.add(r);
            }
        }
        var m = movimentacaoService.registrar(tipo, desc, valor, comp, pag, blank(catId), blank(subId), pessoaId, blank(contaId), blank(grupoId), forma, obs, status, rateios, modo);
        io.success("Movimentacao registrada. ID: " + m.getId());
    }

    private void listarMovs(List<br.com.financeiro.movimentacao.MovimentacaoResumo> list) {
        List<String[]> rows=new ArrayList<>(); rows.add(new String[]{"ID","Data","Tipo","Descricao","Valor","Pessoa","Status"});
        for (var m: list) rows.add(new String[]{m.id, Money.fmtDate(m.dataCompetencia), m.tipo, m.descricao, Money.fmt(m.valor), m.pessoaNome, m.status});
        io.printTable(rows);
    }

    private void listarCategorias(TipoCategoria tipo) {
        List<String[]> rows=new ArrayList<>(); rows.add(new String[]{"ID","Nome"});
        for (Categoria c: categoriaService.listarRaizesAtivas(tipo)) rows.add(new String[]{c.getId(), c.getNome()});
        io.printTable(rows);
    }
    private void listarContas() {
        List<String[]> rows=new ArrayList<>(); rows.add(new String[]{"ID","Nome","Dono"});
        for (var c: contaService.listarAtivasResumos()) rows.add(new String[]{c.getId(), c.getNome(), c.getProprietario()});
        io.printTable(rows);
    }

    private void menuRecorrencias() {
        while (true) {
            io.title("Contas recorrentes");
            io.println("1. Criar  2. Listar  3. Gerar lancamentos pendentes  4. Listar pendentes  5. Confirmar pagamento  6. Pausar  7. Reativar  8. Encerrar  0. Voltar");
            String op = io.ask("Opcao: ");
            switch (op) {
                case "1" -> {
                    String nome = io.ask("Nome: ");
                    String tipo = io.ask("Tipo (ENTRADA/DESPESA): ").trim().toUpperCase();
                    BigDecimal valor = io.askMoney("Valor previsto: ");
                    String pessoaId = io.ask("ID pessoa: ");
                    String contaId = io.askOptional("ID conta (opcional): ");
                    String catId = io.askOptional("ID categoria (opcional): ");
                    String grupoId = io.askOptional("ID grupo (opcional): ");
                    String per = io.ask("Periodicidade (DIARIA/SEMANAL/QUINZENAL/MENSAL/BIMESTRAL/TRIMESTRAL/SEMESTRAL/ANUAL/PERSONALIZADA): ").trim().toUpperCase();
                    Integer intervalo = null; if ("PERSONALIZADA".equals(per)) intervalo = io.askInt("Intervalo em dias: ");
                    String diaStr = io.askOptional("Dia vencimento (1-28, opcional): "); Integer dia = diaStr.isBlank()?null:Integer.parseInt(diaStr.trim());
                    LocalDate inicio = io.askDate("Data inicio");
                    LocalDate fim = io.askDateOptional("Data fim");
                    var c = recorrenciaService.criar(nome,tipo,valor,blank(catId),pessoaId,blank(contaId),blank(grupoId),per,intervalo,dia,inicio,fim);
                    io.success("Recorrencia criada. ID: " + c.getId());
                }
                case "2" -> { List<String[]> rows=new ArrayList<>(); rows.add(new String[]{"ID","Nome","Tipo","Valor","Periodicidade","Ativa"}); for (ContaRecorrente c: recorrenciaService.listar()) rows.add(new String[]{c.getId(), c.getNome(), c.getTipo(), Money.fmt(c.getValorPrevisto()), c.getPeriodicidade(), c.isAtiva()?"Sim":"Nao"}); io.printTable(rows); }
                case "3" -> { LocalDate ate = io.askDate("Gerar ate"); int n = recorrenciaService.gerarLancamentosPendentes(ate); io.success("Lancamentos gerados: " + n + " (idempotente - sem duplicar competencias)."); }
                case "4" -> { var list = recorrenciaService.listarPendentes(); List<String[]> rows=new ArrayList<>(); rows.add(new String[]{"ID","Recorrencia","Competencia","Prevista","Valor","Status"}); for (var l: list) rows.add(new String[]{l.id, l.recorrenciaNome, l.competencia, Money.fmtDate(l.dataPrevista), Money.fmt(l.valorPrevisto), l.status}); io.printTable(rows); }
                case "5" -> { String id = io.ask("ID lancamento recorrente: "); LocalDate dt = io.askDate("Data pagamento/recebimento"); var m = recorrenciaService.confirmarPagamento(id, dt); io.success("Pagamento confirmado. Movimentacao: " + m.getId()); }
                case "6" -> { recorrenciaService.pausar(io.ask("ID recorrencia: ")); io.success("Pausada."); }
                case "7" -> { recorrenciaService.reativar(io.ask("ID recorrencia: ")); io.success("Reativada."); }
                case "8" -> { recorrenciaService.encerrar(io.ask("ID recorrencia: "), io.askDateOptional("Data fim")); io.success("Encerrada."); }
                case "0" -> { return; }
                default -> io.error("Opcao invalida.");
            }
        }
    }

    private void menuCartoes() {
        while (true) {
            io.title("Cartoes e faturas");
            io.println("1. Cadastrar cartao  2. Listar cartoes  3. Ver faturas  4. Pagar fatura  5. Limite disponivel  6. Fechar faturas vencidas  0. Voltar");
            String op = io.ask("Opcao: ");
            switch (op) {
                case "1" -> {
                    imprimirPessoas(pessoaService.listarAtivas());
                    String nome = io.ask("Nome cartao: "); String inst = io.askOptional("Instituicao: "); String titular = io.ask("ID titular: ");
                    BigDecimal limite = io.askMoney("Limite total: "); int fechamento = io.askInt("Dia fechamento (1-28): "); int venc = io.askInt("Dia vencimento (1-28): ");
                    var c = cartaoService.cadastrar(nome, inst, titular, limite, fechamento, venc);
                    io.success("Cartao cadastrado. ID: " + c.getId());
                }
                case "2" -> { List<String[]> rows=new ArrayList<>(); rows.add(new String[]{"ID","Nome","Titular","Limite","Fech.","Venc.","Ativo"}); for (var c: cartaoService.listar()) rows.add(new String[]{c.id, c.nome, c.titularNome, Money.fmt(c.limiteTotal), String.valueOf(c.diaFechamento), String.valueOf(c.diaVencimento), c.ativo?"Sim":"Nao"}); io.printTable(rows); }
                case "3" -> { String id = io.ask("ID cartao: "); List<FaturaCartao> fs = cartaoService.listarFaturas(id); List<String[]> rows=new ArrayList<>(); rows.add(new String[]{"ID","Competencia","Fechamento","Vencimento","Total","Pago","Saldo","Status"}); for (FaturaCartao f: fs) rows.add(new String[]{f.getId(), f.getCompetenciaMes()+"/"+f.getCompetenciaAno(), Money.fmtDate(f.getDataFechamento()), Money.fmtDate(f.getDataVencimento()), Money.fmt(f.getValorTotal()), Money.fmt(f.getValorPago()), Money.fmt(f.getSaldoAberto()), f.getStatus()}); io.printTable(rows); }
                case "4" -> { String faturaId = io.ask("ID fatura: "); listarContas(); String contaId = io.ask("ID conta pagadora: "); BigDecimal valor = io.askMoney("Valor pagamento: "); LocalDate data = io.askDate("Data pagamento"); cartaoService.pagarFatura(faturaId, contaId, valor, data, io.askOptional("Obs: ")); io.success("Pagamento registrado. (Pagamento de fatura nao duplica despesa - liquida o cartao.)"); }
                case "5" -> { String id = io.ask("ID cartao: "); io.println("Limite disponivel: " + Money.fmt(cartaoService.calcularLimiteDisponivel(id))); }
                case "6" -> { cartaoService.fecharFaturasVencidas(); io.success("Faturas atualizadas."); }
                case "0" -> { return; }
                default -> io.error("Opcao invalida.");
            }
        }
    }

    private void menuParcelamentos() {
        while (true) {
            io.title("Compras parceladas");
            io.println("1. Nova compra parcelada  2. Listar compras  3. Ver parcelas  4. Pagar parcela (sem cartao)  5. Antecipar parcela  0. Voltar");
            String op = io.ask("Opcao: ");
            switch (op) {
                case "1" -> {
                    String desc = io.ask("Descricao: ");
                    BigDecimal total = io.askMoney("Valor total: ");
                    int qtd = io.askInt("Quantidade parcelas: ");
                    LocalDate compra = io.askDate("Data compra");
                    LocalDate prim = io.askDate("Primeiro vencimento/competencia");
                    String pessoaId = io.ask("ID pessoa: ");
                    String contaId = io.askOptional("ID conta (se sem cartao): ");
                    String cartaoId = io.askOptional("ID cartao (se no cartao): ");
                    String catId = io.askOptional("ID categoria: ");
                    String grupoId = io.askOptional("ID grupo: ");
                    var c = parcelamentoService.criar(desc, total, qtd, compra, prim, pessoaId, blank(contaId), blank(cartaoId), blank(catId), blank(grupoId));
                    io.success("Compra parcelada criada. ID: " + c.getId() + " (soma parcelas = total, sem duplicidade)");
                }
                case "2" -> { var list = parcelamentoService.listar(); List<String[]> rows=new ArrayList<>(); rows.add(new String[]{"ID","Descricao","Total","Parcelas","Pessoa","Data"}); for (var c: list) rows.add(new String[]{c.id, c.descricao, Money.fmt(c.valorTotal), String.valueOf(c.quantidadeParcelas), c.pessoaNome, Money.fmtDate(c.dataCompra)}); io.printTable(rows); }
                case "3" -> { String id = io.ask("ID compra parcelada: "); List<Parcela> ps = parcelamentoService.listarParcelas(id); List<String[]> rows=new ArrayList<>(); rows.add(new String[]{"ID","N","Valor","Vencimento","Pagamento","Status"}); for (Parcela p: ps) rows.add(new String[]{p.getId(), String.valueOf(p.getNumeroParcela()), Money.fmt(p.getValor()), Money.fmtDate(p.getDataVencimento()), Money.fmtDate(p.getDataPagamento()), p.getStatus()}); io.printTable(rows); }
                case "4" -> { String pid = io.ask("ID parcela: "); LocalDate dt = io.askDate("Data pagamento"); parcelamentoService.pagarParcela(pid, dt); io.success("Parcela paga."); }
                case "5" -> { String pid = io.ask("ID parcela: "); LocalDate dt = io.askDate("Data antecipacao"); parcelamentoService.anteciparParcela(pid, dt); io.success("Parcela antecipada (sem duplicar pagamento)."); }
                case "0" -> { return; }
                default -> io.error("Opcao invalida.");
            }
        }
    }

    private void menuReservas() {
        while (true) {
            io.title("Reservas financeiras");
            io.println("1. Criar  2. Listar  3. Depositar  4. Retirar  5. Historico  0. Voltar");
            String op = io.ask("Opcao: ");
            switch (op) {
                case "1" -> {
                    String nome = io.ask("Nome: "); String desc = io.askOptional("Descricao: "); String pessoaId = io.askOptional("ID pessoa (vazio se grupo): "); String grupoId = io.askOptional("ID grupo (vazio se pessoa): ");
                    BigDecimal objetivo = Money.parse(io.askOptional("Objetivo (valor, vazio=sem): ").isBlank() ? "0" : "0");
                    String objStr = io.askOptional("Objetivo valor (ex 5000,00, vazio=sem): ");
                    BigDecimal obj = objStr.isBlank() ? null : Money.parse(objStr);
                    String saldoIniStr = io.askOptional("Saldo inicial (vazio=0): ");
                    BigDecimal saldoIni = saldoIniStr.isBlank() ? BigDecimal.ZERO : Money.parse(saldoIniStr);
                    var r = reservaService.criar(nome, desc, blank(pessoaId), blank(grupoId), obj, saldoIni);
                    io.success("Reserva criada. ID: " + r.getId());
                }
                case "2" -> { var list = reservaService.listar(); List<String[]> rows=new ArrayList<>(); rows.add(new String[]{"ID","Nome","Dono","Saldo","Objetivo","Ativa"}); for (var r: list) { String prog = r.objetivoValor!=null && r.objetivoValor.signum()>0 ? Money.fmt(r.saldo)+" / "+Money.fmt(r.objetivoValor) : "-"; rows.add(new String[]{r.id, r.nome, r.nomeDono, Money.fmt(r.saldo), prog, r.ativa?"Sim":"Nao"});} io.printTable(rows); }
                case "3" -> { String rid=io.ask("ID reserva: "); listarContas(); String cid=io.ask("ID conta origem: "); BigDecimal v=io.askMoney("Valor deposito: "); LocalDate d=io.askDate("Data"); reservaService.depositar(rid,cid,v,d,io.askOptional("Obs: ")); io.success("Deposito realizado (transferencia interna, nao e despesa)."); }
                case "4" -> { String rid=io.ask("ID reserva: "); listarContas(); String cid=io.ask("ID conta destino: "); BigDecimal v=io.askMoney("Valor retirada: "); LocalDate d=io.askDate("Data"); reservaService.retirar(rid,cid,v,d,io.askOptional("Obs: ")); io.success("Retirada realizada (transferencia interna, nao e receita)."); }
                case "5" -> { String rid=io.ask("ID reserva: "); var list=reservaService.historico(rid); List<String[]> rows=new ArrayList<>(); rows.add(new String[]{"Data","Tipo","Valor","Conta","Obs"}); for (var m:list) rows.add(new String[]{Money.fmtDate(m.data), m.tipo, Money.fmt(m.valor), m.contaNome, nvl(m.observacao)}); io.printTable(rows); }
                case "0" -> { return; }
                default -> io.error("Opcao invalida.");
            }
        }
    }

    private void menuDividas() {
        while (true) {
            io.title("Dividas e emprestimos");
            io.println("1. Cadastrar  2. Listar  3. Registrar pagamento  4. Ver pagamentos  5. Cancelar  0. Voltar");
            String op = io.ask("Opcao: ");
            switch (op) {
                case "1" -> {
                    String desc = io.ask("Descricao: ");
                    String tipo = io.ask("Tipo (BANCARIA/FINANCIAMENTO/LOJA/PESSOAL/FAMILIAR/TERCEIROS/OUTRO): ");
                    String natureza = io.ask("Natureza (PAGAR/RECEBER): ").trim().toUpperCase();
                    String credor = io.ask("Credor: "); String devedor = io.ask("Devedor: ");
                    String pessoaId = io.askOptional("ID pessoa relacionada (opcional): ");
                    BigDecimal valor = io.askMoney("Valor original: ");
                    String taxa = io.askOptional("Taxa juros mensal % (opcional): ");
                    BigDecimal taxaBd = taxa.isBlank()?null:new BigDecimal(taxa.replace(",","."));
                    String qtd = io.askOptional("Qtd parcelas (opcional): "); Integer qtdI = qtd.isBlank()?null:Integer.parseInt(qtd.trim());
                    LocalDate inicio = io.askDate("Data inicio");
                    Divida d = dividaService.criar(desc,tipo,natureza,credor,devedor,blank(pessoaId),valor,taxaBd,qtdI,inicio,io.askOptional("Obs: "));
                    io.success("Divida registrada. ID: " + d.getId());
                }
                case "2" -> { var list=dividaService.listar(); List<String[]> rows=new ArrayList<>(); rows.add(new String[]{"ID","Descricao","Natureza","Original","Saldo","Status"}); for (Divida d:list) rows.add(new String[]{d.getId(), d.getDescricao(), d.getNatureza(), Money.fmt(d.getValorOriginal()), Money.fmt(d.getSaldoPendente()), d.getStatus()}); io.printTable(rows); }
                case "3" -> {
                    String id = io.ask("ID divida: "); listarContas(); String contaId = io.askOptional("ID conta (opcional): ");
                    BigDecimal principal = io.askMoney("Valor principal: ");
                    BigDecimal juros = Money.parse(defaultZero(io.askOptional("Juros: ")));
                    BigDecimal multa = Money.parse(defaultZero(io.askOptional("Multa: ")));
                    BigDecimal desconto = Money.parse(defaultZero(io.askOptional("Desconto: ")));
                    LocalDate data = io.askDate("Data pagamento");
                    dividaService.registrarPagamento(id, null, blank(contaId), data, principal, juros, multa, desconto, io.askOptional("Obs: "));
                    io.success("Pagamento registrado (principal/juros separados; sem duplicidade operacional).");
                }
                case "4" -> { String id=io.ask("ID divida: "); var list=dividaService.listarPagamentos(id); List<String[]> rows=new ArrayList<>(); rows.add(new String[]{"Data","Principal","Juros","Multa","Desconto","Total"}); for (var p:list) rows.add(new String[]{Money.fmtDate(p.getDataPagamento()), Money.fmt(p.getValorPrincipal()), Money.fmt(p.getValorJuros()), Money.fmt(p.getValorMulta()), Money.fmt(p.getValorDesconto()), Money.fmt(p.getValorTotal())}); io.printTable(rows); }
                case "5" -> { String id=io.ask("ID divida: "); if (io.confirm("Confirmar cancelamento?")) { dividaService.cancelar(id, io.askOptional("Justificativa: ")); io.success("Divida cancelada."); } }
                case "0" -> { return; }
                default -> io.error("Opcao invalida.");
            }
        }
    }

    private void menuRelatorios() {
        while (true) {
            io.title("Relatorios");
            io.println("1. Movimentacoes (PDF)  2. Movimentacoes (Excel)  3. Resumo mensal (PDF)  0. Voltar");
            String op = io.ask("Opcao: ");
            try {
                switch (op) {
                    case "1" -> {
                        LocalDate ini = io.askDate("Inicio");
                        LocalDate fim = io.askDate("Fim");
                        String pessoaId = io.askOptional("ID pessoa (vazio=geral): ");
                        String grupoId = io.askOptional("ID grupo (vazio=geral): ");
                        boolean caixa = io.confirm("Usar visao por caixa?");
                        Path p = relatorioService.exportarMovimentacoesPdf(ini, fim, blank(pessoaId), blank(grupoId), caixa);
                        io.success("PDF gerado: " + p.toAbsolutePath());
                    }
                    case "2" -> {
                        LocalDate ini = io.askDate("Inicio");
                        LocalDate fim = io.askDate("Fim");
                        String pessoaId = io.askOptional("ID pessoa (vazio=geral): ");
                        String grupoId = io.askOptional("ID grupo (vazio=geral): ");
                        boolean caixa = io.confirm("Usar visao por caixa?");
                        Path p = relatorioService.exportarMovimentacoesExcel(ini, fim, blank(pessoaId), blank(grupoId), caixa);
                        io.success("Excel gerado: " + p.toAbsolutePath());
                    }
                    case "3" -> {
                        String mesStr = io.ask("Mes/Ano (MM/yyyy): ");
                        YearMonth mes = YearMonth.parse(mesStr.trim(), DateTimeFormatter.ofPattern("MM/yyyy"));
                        Path p = relatorioService.exportarResumoMensalPdf(mes);
                        io.success("PDF gerado: " + p.toAbsolutePath());
                    }
                    case "0" -> { return; }
                    default -> io.error("Opcao invalida.");
                }
            } catch (Exception e) {
                io.error("Falha ao gerar relatorio: " + e.getMessage());
            }
        }
    }

    private void menuAuditoria() {
        io.title("Historico e auditoria");
        var list = auditoriaService.listarRecentes();
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[]{"Data/Hora","Entidade","ID","Operacao"});
        for (var a : list) rows.add(new String[]{String.valueOf(a.getDataHora()), a.getEntidade(), a.getEntidadeId(), a.getOperacao()});
        io.printTable(rows);
        String id = io.askOptional("Ver detalhes por entidade? Informe ENTIDADE:ID (vazio p/ voltar): ");
        if (!id.isBlank() && id.contains(":")) {
            String[] parts = id.split(":", 2);
            var det = auditoriaService.listarPorEntidade(parts[0].trim(), parts[1].trim());
            List<String[]> r2 = new ArrayList<>(); r2.add(new String[]{"Quando","Operacao","Antes","Depois","Justificativa"});
            for (var a : det) r2.add(new String[]{String.valueOf(a.getDataHora()), a.getOperacao(), nvl(a.getValoresAnteriores()), nvl(a.getValoresPosteriores()), nvl(a.getJustificativa())});
            io.printTable(r2);
        }
        io.pause();
    }

    private void menuBackup() {
        while (true) {
            io.title("Backup e restauracao (MySQL)");
            io.println("1. Backup manual  2. Listar backups  3. Restaurar backup  4. Validar arquivo  0. Voltar");
            String op = io.ask("Opcao: ");
            switch (op) {
                case "1" -> { var h = backupService.backupManual(); io.success("Backup criado: " + h.getCaminhoArquivo()); }
                case "2" -> { var list = backupService.listar(); List<String[]> rows=new ArrayList<>(); rows.add(new String[]{"Quando","Tipo","Status","Arquivo","Tam(bytes)"}); for (var b: list) rows.add(new String[]{String.valueOf(b.getCriadoEm()), b.getTipo(), b.getStatus(), b.getCaminhoArquivo(), b.getTamanhoBytes()==null?"-":String.valueOf(b.getTamanhoBytes())}); io.printTable(rows); }
                case "3" -> {
                    String caminho = io.ask("Caminho do arquivo .sql: ");
                    if (!backupService.validarArquivo(caminho)) { io.error("Arquivo invalido ou nao parece dump MySQL."); break; }
                    io.info("ATENCAO: a restauracao vai sobrescrever os dados do banco configurado.");
                    io.info("Um backup preventivo sera criado antes.");
                    boolean conf = io.confirm("CONFIRMA a restauracao?");
                    if (conf) {
                        backupService.restaurar(caminho, true);
                        io.success("Restauracao concluida. Recomenda-se reiniciar a aplicacao.");
                    } else {
                        io.info("Restauracao cancelada.");
                    }
                }
                case "4" -> { String caminho = io.ask("Caminho: "); io.println(backupService.validarArquivo(caminho) ? "Arquivo parece valido." : "Arquivo invalido."); }
                case "0" -> { return; }
                default -> io.error("Opcao invalida.");
            }
        }
    }

    private void menuConfiguracoes() {
        io.title("Configuracoes");
        io.println("Banco (somente leitura - via variaveis de ambiente / application.properties):");
        io.println("  MYSQL_HOST, MYSQL_PORT, MYSQL_DATABASE, MYSQL_USER, MYSQL_PASSWORD");
        io.println("  MYSQLDUMP_PATH=" + props.getMysql().getMysqldump());
        io.println("  MYSQL_PATH=" + props.getMysql().getMysql());
        io.println("  APP_BACKUP_DIR=" + backupService.getBackupDir());
        io.println("  APP_REPORTS_DIR=" + relatorioService.getReportsDir());
        io.println("");
        io.println("Politica de retencao de backups: 20 ultimos (padrao).");
        io.println("Para alterar, edite variaveis de ambiente e reinicie a aplicacao.");
        io.pause();
    }

    private String blank(String s) { return (s == null || s.isBlank()) ? null : s.trim(); }
    private String nvl(String s) { return s == null ? "" : s; }
    private String defaultZero(String s) { return (s == null || s.isBlank()) ? "0" : s.trim(); }
}




