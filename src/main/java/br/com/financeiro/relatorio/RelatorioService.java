package br.com.financeiro.relatorio;
import br.com.financeiro.common.BusinessException;
import br.com.financeiro.common.Money;
import br.com.financeiro.common.StatusMovimentacao;
import br.com.financeiro.common.TipoMovimentacao;
import br.com.financeiro.movimentacao.Movimentacao;
import br.com.financeiro.movimentacao.MovimentacaoRepository;
import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.awt.Color;
import java.io.FileOutputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class RelatorioService {
    private final MovimentacaoRepository movRepo;
    private final br.com.financeiro.config.AppProperties props;

    public RelatorioService(MovimentacaoRepository movRepo, br.com.financeiro.config.AppProperties props) {
        this.movRepo = movRepo; this.props = props;
    }

    public String getReportsDir() { return props.getReports().getDir() == null ? "reports" : props.getReports().getDir(); }

    public Path resolverArquivoSeguro(String nomeArquivo) {
        if (nomeArquivo == null || nomeArquivo.isBlank()) throw new BusinessException("Arquivo inválido.");
        String nome = Path.of(nomeArquivo).getFileName().toString();
        if (!nome.equals(nomeArquivo)) throw new BusinessException("Nome de arquivo inválido.");
        if (!nome.matches("[a-zA-Z0-9._-]+\\.(pdf|xlsx)")) throw new BusinessException("Tipo de arquivo inválido.");
        Path base = Path.of(getReportsDir()).toAbsolutePath().normalize();
        Path resolved = base.resolve(nome).normalize();
        if (!resolved.startsWith(base)) throw new BusinessException("Caminho de arquivo inválido.");
        return resolved;
    }

    @Transactional(readOnly = true)
    public Path exportarMovimentacoesPdf(LocalDate inicio, LocalDate fim, String pessoaId, String grupoId, boolean porCaixa) throws Exception {
        Files.createDirectories(Path.of(getReportsDir()));
        List<Movimentacao> lista = movRepo.filtrar(blank(pessoaId), blank(grupoId), null, inicio, fim);
        if (porCaixa) {
            lista = lista.stream().filter(m -> m.getDataCaixa() != null && !m.getDataCaixa().isBefore(inicio) && !m.getDataCaixa().isAfter(fim)).toList();
        }
        String nome = "movimentacoes_" + inicio + "_a_" + fim + "_" + ts() + ".pdf";
        Path out = Path.of(getReportsDir(), nome);
        Document doc = new Document(PageSize.A4.rotate());
        try (FileOutputStream fos = new FileOutputStream(out.toFile())) {
            PdfWriter.getInstance(doc, fos);
            doc.open();
            Font title = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14);
            Font normal = FontFactory.getFont(FontFactory.HELVETICA, 9);
            doc.add(new Paragraph("Relatório de Movimentações (" + (porCaixa ? "Caixa" : "Competência") + ")", title));
            doc.add(new Paragraph("Período: " + Money.fmtDate(inicio) + " a " + Money.fmtDate(fim)));
            doc.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(new float[]{2,2,5,2,3,3,2});
            table.setWidthPercentage(100);
            addHeader(table, "Data", "Tipo", "Descrição", "Valor", "Pessoa", "Categoria", "Status");
            BigDecimal totalEnt = BigDecimal.ZERO, totalDesp = BigDecimal.ZERO;
            for (Movimentacao m : lista) {
                LocalDate data = porCaixa ? m.getDataCaixa() : m.getDataCompetencia();
                table.addCell(cell(Money.fmtDate(data), normal));
                table.addCell(cell(m.getTipo().name(), normal));
                table.addCell(cell(m.getDescricao(), normal));
                table.addCell(cell(Money.fmt(m.getValor()), normal));
                table.addCell(cell(m.getPessoa() != null ? m.getPessoa().getNome() : "-", normal));
                table.addCell(cell(m.getCategoria() != null ? m.getCategoria().getNome() : "-", normal));
                table.addCell(cell(m.getStatus().name(), normal));
                if (m.getStatus() == StatusMovimentacao.EFETIVADA) {
                    if (m.getTipo() == TipoMovimentacao.ENTRADA) totalEnt = totalEnt.add(m.getValor());
                    else totalDesp = totalDesp.add(m.getValor());
                }
            }
            doc.add(table);
            doc.add(new Paragraph(" "));
            doc.add(new Paragraph("Total entradas (efetivadas): " + Money.fmt(totalEnt), normal));
            doc.add(new Paragraph("Total despesas (efetivadas): " + Money.fmt(totalDesp), normal));
            doc.add(new Paragraph("Resultado: " + Money.fmt(totalEnt.subtract(totalDesp)), normal));
            doc.close();
        }
        return out;
    }

    @Transactional(readOnly = true)
    public Path exportarMovimentacoesExcel(LocalDate inicio, LocalDate fim, String pessoaId, String grupoId, boolean porCaixa) throws Exception {
        Files.createDirectories(Path.of(getReportsDir()));
        List<Movimentacao> lista = movRepo.filtrar(blank(pessoaId), blank(grupoId), null, inicio, fim);
        String nome = "movimentacoes_" + inicio + "_a_" + fim + "_" + ts() + ".xlsx";
        Path out = Path.of(getReportsDir(), nome);
        try (Workbook wb = new XSSFWorkbook(); FileOutputStream fos = new FileOutputStream(out.toFile())) {
            Sheet sh = wb.createSheet("Movimentações");
            int r = 0;
            org.apache.poi.ss.usermodel.Row header = sh.createRow(r++);
            String[] cols = {"Data competência","Data caixa","Tipo","Descrição","Valor","Pessoa","Conta","Categoria","Status"};
            for (int i=0;i<cols.length;i++) header.createCell(i).setCellValue(cols[i]);
            for (Movimentacao m : lista) {
                org.apache.poi.ss.usermodel.Row row = sh.createRow(r++);
                row.createCell(0).setCellValue(Money.fmtDate(m.getDataCompetencia()));
                row.createCell(1).setCellValue(Money.fmtDate(m.getDataCaixa()));
                row.createCell(2).setCellValue(m.getTipo().name());
                row.createCell(3).setCellValue(m.getDescricao());
                row.createCell(4).setCellValue(m.getValor().doubleValue());
                row.createCell(5).setCellValue(m.getPessoa()!=null?m.getPessoa().getNome():"-");
                row.createCell(6).setCellValue(m.getConta()!=null?m.getConta().getNome():"-");
                row.createCell(7).setCellValue(m.getCategoria()!=null?m.getCategoria().getNome():"-");
                row.createCell(8).setCellValue(m.getStatus().name());
            }
            for (int i=0;i<cols.length;i++) sh.autoSizeColumn(i);
            wb.write(fos);
        }
        return out;
    }

    @Transactional(readOnly = true)
    public Path exportarResumoMensalPdf(YearMonth mes) throws Exception {
        Files.createDirectories(Path.of(getReportsDir()));
        LocalDate inicio = mes.atDay(1); LocalDate fim = mes.atEndOfMonth();
        BigDecimal ent = n(movRepo.somaPorTipoPeriodoCompetencia(TipoMovimentacao.ENTRADA, StatusMovimentacao.EFETIVADA, inicio, fim));
        BigDecimal desp = n(movRepo.somaPorTipoPeriodoCompetencia(TipoMovimentacao.DESPESA, StatusMovimentacao.EFETIVADA, inicio, fim));
        String nome = "resumo_mensal_" + mes + "_" + ts() + ".pdf";
        Path out = Path.of(getReportsDir(), nome);
        Document doc = new Document(PageSize.A4);
        try (FileOutputStream fos = new FileOutputStream(out.toFile())) {
            PdfWriter.getInstance(doc, fos);
            doc.open();
            Font title = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
            Font normal = FontFactory.getFont(FontFactory.HELVETICA, 11);
            doc.add(new Paragraph("Resumo Financeiro Mensal - " + mes, title));
            doc.add(new Paragraph(" "));
            doc.add(new Paragraph("Entradas (competência): " + Money.fmt(ent), normal));
            doc.add(new Paragraph("Despesas (competência): " + Money.fmt(desp), normal));
            doc.add(new Paragraph("Resultado: " + Money.fmt(ent.subtract(desp)), normal));
            doc.add(new Paragraph(" "));
            doc.add(new Paragraph("Gerado em: " + Money.fmtDate(LocalDate.now()), normal));
            doc.close();
        }
        return out;
    }

    private void addHeader(PdfPTable table, String... cols) {
        Font f = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.WHITE);
        for (String c : cols) {
            PdfPCell cell = new PdfPCell(new Phrase(c, f));
            cell.setBackgroundColor(new Color(60, 60, 60));
            table.addCell(cell);
        }
    }
    private PdfPCell cell(String t, Font f){ return new PdfPCell(new Phrase(t==null?"":t, f)); }
    private String ts(){ return DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss").format(java.time.LocalDateTime.now()); }
    private String blank(String s){ return (s==null||s.isBlank())?null:s; }
    private BigDecimal n(BigDecimal v){ return v==null?BigDecimal.ZERO:v; }
}
