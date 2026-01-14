package ru.promo.finance.service;

import ru.promo.finance.util.Money;
import ru.promo.finance.util.TableFormatter;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ReportService {

    public String buildStatsReport(StatsResult r) {
        StringBuilder sb = new StringBuilder();

        sb.append("=== Сводка ===\n");
        sb.append("Общий доход: ").append(Money.fmt(r.getTotalIncome())).append("\n");
        sb.append("Общие расходы: ").append(Money.fmt(r.getTotalExpense())).append("\n");
        sb.append("Баланс: ").append(Money.fmt(r.getTotalIncome() - r.getTotalExpense())).append("\n\n");

        if (!r.getMissingCategories().isEmpty()) {
            sb.append("⚠ Категории не найдены: ").append(String.join(", ", r.getMissingCategories())).append("\n\n");
        }

        if (!r.getIncomeByCategory().isEmpty()) {
            sb.append("Доходы по категориям:\n");
            sb.append(mapToTable(r.getIncomeByCategory(), "Категория", "Сумма")).append("\n");
        }

        if (!r.getExpenseByCategory().isEmpty()) {
            sb.append("Расходы по категориям:\n");
            sb.append(mapToTable(r.getExpenseByCategory(), "Категория", "Сумма")).append("\n");
        }

        if (!r.getBudgetStatusByCategory().isEmpty()) {
            sb.append("Бюджеты (категория / бюджет / потрачено / остаток):\n");
            List<String[]> rows = new ArrayList<>();
            for (Map.Entry<String, BudgetStatus> e : r.getBudgetStatusByCategory().entrySet()) {
                BudgetStatus bs = e.getValue();
                rows.add(new String[]{
                        e.getKey(),
                        Money.fmt(bs.getBudget()),
                        Money.fmt(bs.getSpent()),
                        Money.fmt(bs.getRemaining())
                });
            }
            sb.append(TableFormatter.format(new String[]{"Категория", "Бюджет", "Потрачено", "Остаток"}, rows));
            sb.append("\n");
        }

        if (!r.getWarnings().isEmpty()) {
            sb.append("Предупреждения:\n");
            for (String w : r.getWarnings()) {
                sb.append("- ").append(w).append("\n");
            }
        }

        return sb.toString();
    }

    private String mapToTable(Map<String, Double> map, String h1, String h2) {
        List<String[]> rows = new ArrayList<>();
        for (Map.Entry<String, Double> e : map.entrySet()) {
            rows.add(new String[]{e.getKey(), Money.fmt(e.getValue())});
        }
        return TableFormatter.format(new String[]{h1, h2}, rows);
    }
}
