package ru.promo.finance.core;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * DTO для сохранения/загрузки кошелька.
 * Нужен, чтобы Jackson легко сериализовал данные.
 */
public class WalletSnapshot {

    private List<Operation> operations = new ArrayList<>();
    private Map<String, Double> budgetsByCategory = new HashMap<>();

    public WalletSnapshot() { }

    public WalletSnapshot(List<Operation> operations, Map<String, Double> budgetsByCategory) {
        this.operations = operations;
        this.budgetsByCategory = budgetsByCategory;
    }

    public List<Operation> getOperations() {
        return operations;
    }

    public void setOperations(List<Operation> operations) {
        this.operations = operations;
    }

    public Map<String, Double> getBudgetsByCategory() {
        return budgetsByCategory;
    }

    public void setBudgetsByCategory(Map<String, Double> budgetsByCategory) {
        this.budgetsByCategory = budgetsByCategory;
    }
}
