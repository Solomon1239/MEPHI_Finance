package ru.promo.finance.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import ru.promo.finance.core.Operation;
import ru.promo.finance.core.Wallet;
import ru.promo.finance.core.WalletSnapshot;
import ru.promo.finance.infra.WalletRepository;
import ru.promo.finance.util.Validation;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * Доп. задание из критериев: экспорт/импорт снимка состояния кошелька.
 * Поддерживаем JSON (через Jackson) и CSV (простая реализация).
 */
public class ExportImportService {

    private final WalletRepository walletRepo;
    private final ObjectMapper mapper;

    public ExportImportService(WalletRepository walletRepo, ObjectMapper mapper) {
        this.walletRepo = walletRepo;
        this.mapper = mapper;
    }

    public void exportWalletJson(String login, Path file) throws IOException {
        Wallet wallet = walletRepo.getOrCreate(login);
        WalletSnapshot snap = WalletMapper.toSnapshot(wallet);
        if (file.getParent() != null) {
            Files.createDirectories(file.getParent());
        }
        mapper.writeValue(file.toFile(), snap);
    }

    public void importWalletJson(String login, Path file) throws IOException {
        if (!Files.exists(file)) {
            throw new IllegalArgumentException("Файл не найден: " + file);
        }
        WalletSnapshot snap = mapper.readValue(file.toFile(), WalletSnapshot.class);
        Wallet wallet = WalletMapper.fromSnapshot(snap);
        walletRepo.put(login, wallet);
    }

    public void exportWalletCsv(String login, Path file) throws IOException {
        Wallet wallet = walletRepo.getOrCreate(login);
        if (file.getParent() != null) {
            Files.createDirectories(file.getParent());
        }

        StringBuilder sb = new StringBuilder();
        sb.append("# budgets\n");
        for (Map.Entry<String, Double> e : wallet.getBudgetsByCategory().entrySet()) {
            sb.append(escape(e.getKey()))
                    .append(",")
                    .append(e.getValue())
                    .append("\n");
        }

        sb.append("\n# operations\n");
        sb.append("id,type,category,amount,timestamp,note\n");

        DateTimeFormatter fmt = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
        for (Operation op : wallet.getOperations()) {
            sb.append(op.getId()).append(",")
                    .append(op.getType()).append(",")
                    .append(escape(op.getCategory())).append(",")
                    .append(op.getAmount()).append(",")
                    .append(op.getTimestamp().format(fmt)).append(",")
                    .append(escape(op.getNote()))
                    .append("\n");
        }

        Files.writeString(file, sb.toString(), StandardCharsets.UTF_8);
    }

    public void importWalletCsv(String login, Path file) throws IOException {
        if (!Files.exists(file)) {
            throw new IllegalArgumentException("Файл не найден: " + file);
        }

        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        Wallet wallet = new Wallet();

        boolean inBudgets = false;
        boolean inOps = false;

        for (String rawLine : lines) {
            String line = rawLine == null ? "" : rawLine.trim();
            if (line.isEmpty())
                continue;

            if (line.startsWith("#")) {
                inBudgets = line.equalsIgnoreCase("# budgets");
                inOps = line.equalsIgnoreCase("# operations");
                continue;
            }

            if (inOps && line.startsWith("id,")) {
                // header
                continue;
            }

            if (inBudgets && !inOps) {
                // category,budget
                String[] parts = splitCsv(line, 2);
                if (parts.length < 2)
                    continue;

                String cat = unescape(parts[0]);
                double budget = Validation.requireNonNegativeAmount(parts[1], "Бюджет");
                wallet.setBudget(cat, budget);

            } else if (inOps) {
                // id,type,category,amount,timestamp,note
                String[] p = splitCsv(line, 6);
                if (p.length < 6)
                    continue;

                ru.promo.finance.core.OperationType type = ru.promo.finance.core.OperationType.valueOf(p[1]);

                String category = unescape(p[2]);
                double amount = Validation.requirePositiveAmount(p[3], "Сумма");
                java.time.LocalDateTime ts = java.time.LocalDateTime.parse(p[4]);
                String note = unescape(p[5]);

                // id игнорируем — создадим новые UUID при чтении, это нормально для учебного
                wallet.addOperation(new Operation(type, category, amount, ts, note));
            }
        }

        walletRepo.put(login, wallet);
    }

    private static String escape(String s) {
        if (s == null)
            return "";
        String v = s.replace("\"", "\"\"");
        if (v.contains(",") || v.contains("\n") || v.contains("\r")) {
            return "\"" + v + "\"";
        }
        return v;
    }

    private static String unescape(String s) {
        if (s == null)
            return null;
        String v = s;
        if (v.startsWith("\"") && v.endsWith("\"") && v.length() >= 2) {
            v = v.substring(1, v.length() - 1).replace("\"\"", "\"");
        }
        return v;
    }

    // Очень простой CSV split (нам достаточно): поддерживает кавычки и "" внутри
    // кавычек.
    private static String[] splitCsv(String line, int expected) {
        String[] out = new String[expected];
        int idx = 0;

        StringBuilder cur = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);

            if (ch == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    cur.append('"');
                    i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (ch == ',' && !inQuotes) {
                if (idx < expected) {
                    out[idx++] = cur.toString();
                }
                cur.setLength(0);
            } else {
                cur.append(ch);
            }
        }

        if (idx < expected) {
            out[idx++] = cur.toString();
        }

        int actual = 0;
        for (String s : out) {
            if (s != null)
                actual++;
        }

        String[] trimmed = new String[actual];
        System.arraycopy(out, 0, trimmed, 0, actual);
        return trimmed;
    }
}
