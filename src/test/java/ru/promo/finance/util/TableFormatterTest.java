package ru.promo.finance.util;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TableFormatterTest {

    @Test
    void formatsHeaderAndRows() {
        String s = TableFormatter.format(
                new String[]{"A", "B"},
                List.of(new String[]{"1", "2"}, new String[]{"10", "20"})
        );
        assertTrue(s.contains("A"));
        assertTrue(s.contains("10"));
        assertTrue(s.contains("-+-"));
    }
}
