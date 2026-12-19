package br.com.financeiro.cli;
import br.com.financeiro.common.Money;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class ConsoleIO {
    private final Scanner scanner = new Scanner(System.in);

    public void println(String s){ System.out.println(s); }
    public void print(String s){ System.out.print(s); }
    public void line(){ println("------------------------------------------------------------"); }
    public void title(String t){ line(); println("  " + t); line(); }

    public String ask(String label) {
        print(label);
        return scanner.nextLine().trim();
    }
    public String askOptional(String label) {
        print(label);
        String v = scanner.nextLine();
        return v == null ? "" : v.trim();
    }
    public int askInt(String label) {
        while (true) {
            String v = ask(label);
            try { return Integer.parseInt(v.trim()); }
            catch (Exception e) { println("Número inválido. Tente novamente."); }
        }
    }
    public BigDecimal askMoney(String label) {
        while (true) {
            String v = ask(label);
            try { return Money.parse(v); }
            catch (Exception e) { println(e.getMessage()); }
        }
    }
    public LocalDate askDate(String label) {
        while (true) {
            String v = ask(label + " (dd/mm/aaaa): ");
            if (v.isBlank()) { println("Data obrigatória."); continue; }
            try {
                return LocalDate.parse(v.trim(), Money.DATE_BR);
            } catch (DateTimeParseException e) {
                println("Data inválida. Use dd/mm/aaaa.");
            }
        }
    }
    public LocalDate askDateOptional(String label) {
        while (true) {
            String v = ask(label + " (dd/mm/aaaa, vazio = nenhum): ");
            if (v.isBlank()) return null;
            try { return LocalDate.parse(v.trim(), Money.DATE_BR); }
            catch (DateTimeParseException e) { println("Data inválida. Use dd/mm/aaaa."); }
        }
    }
    public boolean confirm(String label) {
        String v = ask(label + " (S/N): ");
        return v.equalsIgnoreCase("s") || v.equalsIgnoreCase("sim");
    }
    public void pause() {
        ask("Pressione ENTER para continuar...");
    }
    public void success(String msg){ println("[OK] " + msg); }
    public void error(String msg){ println("[ERRO] " + msg); }
    public void info(String msg){ println("[INFO] " + msg); }

    public void printTable(List<String[]> rows) {
        if (rows == null || rows.isEmpty()) { println("(sem registros)"); return; }
        int cols = rows.get(0).length;
        int[] widths = new int[cols];
        for (String[] r : rows) {
            for (int i = 0; i < cols; i++) {
                int len = r[i] == null ? 0 : r[i].length();
                if (len > widths[i]) widths[i] = len;
            }
        }
        for (int i = 0; i < widths.length; i++) widths[i] = Math.min(widths[i] + 2, 42);
        StringBuilder sep = new StringBuilder("+");
        for (int w : widths) { sep.append("-".repeat(w)).append("+"); }
        boolean header = true;
        for (String[] r : rows) {
            StringBuilder line = new StringBuilder("|");
            for (int i = 0; i < cols; i++) {
                String cell = r[i] == null ? "" : r[i];
                if (cell.length() > widths[i]-1) cell = cell.substring(0, widths[i]-4) + "...";
                line.append(" ").append(padRight(cell, widths[i]-1)).append("|");
            }
            if (header) { println(sep.toString()); }
            println(line.toString());
            if (header) { println(sep.toString()); header = false; }
        }
        println(sep.toString());
    }
    private String padRight(String s, int n) { if (s.length() >= n) return s; return s + " ".repeat(n - s.length()); }
}
