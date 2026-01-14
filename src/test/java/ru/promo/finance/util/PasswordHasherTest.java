package ru.promo.finance.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordHasherTest {

    @Test
    void sha256IsDeterministic() {
        String h1 = PasswordHasher.sha256("1234");
        String h2 = PasswordHasher.sha256("1234");
        assertEquals(h1, h2);
    }

    @Test
    void sha256DifferentForDifferentPasswords() {
        assertNotEquals(PasswordHasher.sha256("1234"), PasswordHasher.sha256("12345"));
    }
}
