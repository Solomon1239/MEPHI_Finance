package ru.promo.finance.util;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Locale;

public final class Validation {

    private Validation() { }

    public static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " не может быть пустым");
        }
        return value.trim();
    }

    public static double requirePositiveAmount(String value, String fieldName) {
        requireNonBlank(value, fieldName);
        try {
            // Поддерживаем и точку, и запятую.
            String normalized = value.trim().replace(',', '.');
            double amount = Double.parseDouble(normalized);
            if (amount <= 0) {
                throw new IllegalArgumentException(fieldName + " должен быть больше 0");
            }
            return amount;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " должен быть числом, например 1500 или 1500.50");
        }
    }

    public static double requireNonNegativeAmount(String value, String fieldName) {
        requireNonBlank(value, fieldName);
        try {
            String normalized = value.trim().replace(',', '.');
            double amount = Double.parseDouble(normalized);
            if (amount < 0) {
                throw new IllegalArgumentException(fieldName + " не может быть отрицательным");
            }
            return amount;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " должен быть числом, например 4000");
        }
    }

    public static LocalDate parseDateOrThrow(String value, String fieldName) {
        requireNonBlank(value, fieldName);
        try {
            return LocalDate.parse(value.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(fieldName + " должен быть в формате YYYY-MM-DD, например 2026-01-14");
        }
    }

    public static String normalizeCategory(String raw) {
        String c = requireNonBlank(raw, "Категория");
        // Нормализуем: первая буква заглавная, остальные как было? Сделаем просто trim.
        return c;
    }

    public static String normalizeLogin(String raw) {
        String login = requireNonBlank(raw, "Логин").toLowerCase(Locale.ROOT);
        if (!login.matches("[a-z0-9._-]{3,32}")) {
            throw new IllegalArgumentException("Логин должен быть 3-32 символа: латиница/цифры/._-");
        }
        return login;
    }

    public static String requirePassword(String raw) {
        String pwd = requireNonBlank(raw, "Пароль");
        if (pwd.length() < 4) {
            throw new IllegalArgumentException("Пароль слишком короткий (минимум 4 символа)");
        }
        return pwd;
    }
}
