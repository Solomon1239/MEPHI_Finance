package ru.promo.finance.util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Простая табличка для CLI (моноширинный вывод).
 * Используем, чтобы сделать отчёты читабельнее.
 */
public final class TableFormatter {

    private TableFormatter() { }

    public static String format(String[] header, List<String[]> rows) {
        List<String[]> all = new ArrayList<>();
        all.add(header);
        all.addAll(rows);

        int cols = header.length;
        int[] widths = new int[cols];
        Arrays.fill(widths, 0);

        for (String[] r : all) {
            for (int c = 0; c < cols; c++) {
                String cell = c < r.length ? String.valueOf(r[c]) : "";
                widths[c] = Math.max(widths[c], cell.length());
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append(rowLine(header, widths)).append("\n");
        sb.append(separatorLine(widths)).append("\n");
        for (String[] r : rows) {
            sb.append(rowLine(r, widths)).append("\n");
        }
        return sb.toString();
    }

    private static String rowLine(String[] row, int[] widths) {
        StringBuilder sb = new StringBuilder();
        for (int c = 0; c < widths.length; c++) {
            String cell = c < row.length ? String.valueOf(row[c]) : "";
            sb.append(padRight(cell, widths[c]));
            if (c != widths.length - 1) sb.append(" | ");
        }
        return sb.toString();
    }

    private static String separatorLine(int[] widths) {
        StringBuilder sb = new StringBuilder();
        for (int c = 0; c < widths.length; c++) {
            sb.append("-".repeat(widths[c]));
            if (c != widths.length - 1) sb.append("-+-");
        }
        return sb.toString();
    }

    private static String padRight(String s, int width) {
        if (s.length() >= width) return s;
        return s + " ".repeat(width - s.length());
    }
}
