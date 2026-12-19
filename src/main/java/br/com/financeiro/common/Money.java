package br.com.financeiro.common;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class Money {
    public static final Locale PT_BR = Locale.of("pt", "BR");
    public static final DateTimeFormatter DATE_BR = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final NumberFormat CURRENCY = NumberFormat.getCurrencyInstance(PT_BR);

    private Money() {}

    public static BigDecimal nvl(BigDecimal v) { return v == null ? BigDecimal.ZERO : v; }

    public static BigDecimal scale(BigDecimal v) {
        return nvl(v).setScale(2, RoundingMode.HALF_EVEN);
    }

    public static String fmt(BigDecimal v) {
        synchronized (CURRENCY) { return CURRENCY.format(scale(v)); }
    }

    public static String fmtDate(LocalDate d) { return d == null ? "-" : d.format(DATE_BR); }

    public static BigDecimal parse(String raw) {
        if (raw == null) throw new BusinessException("Valor inválido.");
        String s = raw.trim().replace("R$", "").replace(" ", "");
        if (s.isEmpty()) throw new BusinessException("Valor inválido.");
        // accepts 1.234,56 or 1234.56 or 1234,56
        if (s.contains(",") && s.contains(".")) {
            s = s.replace(".", "").replace(",", ".");
        } else if (s.contains(",")) {
            s = s.replace(",", ".");
        }
        try {
            return scale(new BigDecimal(s));
        } catch (NumberFormatException e) {
            throw new BusinessException("Valor inválido: " + raw);
        }
    }

    public static boolean positive(BigDecimal v) { return v != null && v.compareTo(BigDecimal.ZERO) > 0; }
    public static boolean negative(BigDecimal v) { return v != null && v.compareTo(BigDecimal.ZERO) < 0; }
    public static boolean isZero(BigDecimal v) { return scale(v).compareTo(BigDecimal.ZERO) == 0; }
}
