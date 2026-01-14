package ru.promo.finance.service;

import java.util.List;
import java.util.Map;

/**
 * Результат подсчёта: суммы + бюджеты + предупреждения.
 */
public class StatsResult {
    private final double totalIncome;
    private final double totalExpense;
    private final Map<String, Double> incomeByCategory;
    private final Map<String, Double> expenseByCategory;
    private final Map<String, BudgetStatus> budgetStatusByCategory;
    private final List<String> warnings;
    private final List<String> missingCategories;

    public StatsResult(double totalIncome,
                       double totalExpense,
                       Map<String, Double> incomeByCategory,
                       Map<String, Double> expenseByCategory,
                       Map<String, BudgetStatus> budgetStatusByCategory,
                       List<String> warnings,
                       List<String> missingCategories) {
        this.totalIncome = totalIncome;
        this.totalExpense = totalExpense;
        this.incomeByCategory = incomeByCategory;
        this.expenseByCategory = expenseByCategory;
        this.budgetStatusByCategory = budgetStatusByCategory;
        this.warnings = warnings;
        this.missingCategories = missingCategories;
    }

    public double getTotalIncome() {
        return totalIncome;
    }

    public double getTotalExpense() {
        return totalExpense;
    }

    public Map<String, Double> getIncomeByCategory() {
        return incomeByCategory;
    }

    public Map<String, Double> getExpenseByCategory() {
        return expenseByCategory;
    }

    public Map<String, BudgetStatus> getBudgetStatusByCategory() {
        return budgetStatusByCategory;
    }

    public List<String> getWarnings() {
        return warnings;
    }

    public List<String> getMissingCategories() {
        return missingCategories;
    }
}
