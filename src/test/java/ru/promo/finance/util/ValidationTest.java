package ru.promo.finance.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ValidationTest {

    @Test
    void positiveAmountParsesComma() {
        assertEquals(10.5, Validation.requirePositiveAmount("10,5", "amount"), 0.0001);
    }

    @Test
    void positiveAmountRejectsNonPositive() {
        Exception ex = assertThrows(IllegalArgumentException.class,
                () -> Validation.requirePositiveAmount("0", "amount"));
        assertTrue(ex.getMessage().contains("больше 0"));
    }

    @Test
    void normalizeLoginLowercases() {
        assertEquals("john_doe", Validation.normalizeLogin("John_Doe"));
    }

    @Test
    void normalizeLoginRejectsBadChars() {
        assertThrows(IllegalArgumentException.class, () -> Validation.normalizeLogin("вася"));
        assertThrows(IllegalArgumentException.class, () -> Validation.normalizeLogin("a"));
    }
}
