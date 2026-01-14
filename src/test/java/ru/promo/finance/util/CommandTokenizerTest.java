package ru.promo.finance.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class CommandTokenizerTest {

    @Test
    void splitsBySpaces() {
        List<String> t = CommandTokenizer.tokenize("add-expense Food 300 note");
        assertEquals(List.of("add-expense", "Food", "300", "note"), t);
    }

    @Test
    void supportsQuotes() {
        List<String> t = CommandTokenizer.tokenize("add-expense \"Коммунальные услуги\" 3000");
        assertEquals(List.of("add-expense", "Коммунальные услуги", "3000"), t);
    }
}
