package ru.promo.finance.core;

import java.util.*;

/**
 * Кошелёк пользователя: операции + бюджеты.
 * Баланс всегда можно вычислить как доходы - расходы.
 */
public class Wallet {

    private final List<Operation> operations = new ArrayList<>();
    // Делаем map регистронезависимой, чтобы "Еда" и "еда" считались одной категорией.
    private final Map<String, Double> budgetsByCategory = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

    public List<Operation> getOperations() {
        return operations;
    }

    public Map<String, Double> getBudgetsByCategory() {
        return budgetsByCategory;
    }

    public void addOperation(Operation op) {
        operations.add(Objects.requireNonNull(op));
    }

    public void setBudget(String category, double budget) {
        budgetsByCategory.put(Objects.requireNonNull(category), budget);
    }

    public void removeBudget(String category) {
        budgetsByCategory.remove(category);
    }

    public Set<String> getAllCategories() {
        Set<String> cats = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (Operation op : operations) {
            cats.add(op.getCategory());
        }
        cats.addAll(budgetsByCategory.keySet());
        return cats;
    }
}
