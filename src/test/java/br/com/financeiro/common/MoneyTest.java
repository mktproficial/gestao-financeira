package br.com.financeiro.common;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

class MoneyTest {
    @Test
    void parseAndFormat() {
        assertEquals(new BigDecimal("1234.56"), Money.parse("1.234,56"));
        assertEquals(new BigDecimal("10.00"), Money.parse("10"));
        assertEquals(new BigDecimal("10.50"), Money.parse("10,5"));
    }
    @Test
    void scaleRoundsHalfEven() {
        assertEquals(new BigDecimal("10.12"), Money.scale(new BigDecimal("10.124")));
    }
}
