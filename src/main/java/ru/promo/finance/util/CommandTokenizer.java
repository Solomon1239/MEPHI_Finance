package ru.promo.finance.util;

import java.util.ArrayList;
import java.util.List;

/**
 * Разбор строки команды на токены.
 * Поддерживает кавычки: add-expense "Коммунальные услуги" 3000
 */
public final class CommandTokenizer {

    private CommandTokenizer() { }

    public static List<String> tokenize(String line) {
        List<String> tokens = new ArrayList<>();
        if (line == null) {
            return tokens;
        }
        String s = line.trim();
        if (s.isEmpty()) {
            return tokens;
        }

        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);

            if (ch == '"') {
                inQuotes = !inQuotes;
                continue;
            }

            if (!inQuotes && Character.isWhitespace(ch)) {
                if (current.length() > 0) {
                    tokens.add(current.toString());
                    current.setLength(0);
                }
            } else {
                current.append(ch);
            }
        }

        if (current.length() > 0) {
            tokens.add(current.toString());
        }

        return tokens;
    }
}
