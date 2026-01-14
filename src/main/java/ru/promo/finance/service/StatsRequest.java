package ru.promo.finance.service;

import ru.promo.finance.util.DateRange;

import java.util.Set;

/**
 * Параметры для подсчёта статистики.
 * categories == null или пусто => считаем по всем категориям.
 */
public class StatsRequest {
    private final Set<String> categories;
    private final DateRange dateRange;

    public StatsRequest(Set<String> categories, DateRange dateRange) {
        this.categories = categories;
        this.dateRange = dateRange == null ? DateRange.empty() : dateRange;
    }

    public Set<String> getCategories() {
        return categories;
    }

    public DateRange getDateRange() {
        return dateRange;
    }
}
