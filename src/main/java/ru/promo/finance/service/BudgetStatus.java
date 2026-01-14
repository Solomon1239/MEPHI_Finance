package ru.promo.finance.service;

public class BudgetStatus {
    private final double budget;
    private final double spent;
    private final double remaining;

    public BudgetStatus(double budget, double spent) {
        this.budget = budget;
        this.spent = spent;
        this.remaining = budget - spent;
    }

    public double getBudget() {
        return budget;
    }

    public double getSpent() {
        return spent;
    }

    public double getRemaining() {
        return remaining;
    }
}
