package ru.promo.finance.util;

import java.time.LocalDate;
import java.time.LocalDateTime;

public final class DateRange {

    private final LocalDate from;
    private final LocalDate to;

    public DateRange(LocalDate from, LocalDate to) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new IllegalArgumentException("Дата 'from' не может быть позже даты 'to'");
        }
        this.from = from;
        this.to = to;
    }

    public LocalDate getFrom() {
        return from;
    }

    public LocalDate getTo() {
        return to;
    }

    public boolean contains(LocalDateTime dt) {
        LocalDate d = dt.toLocalDate();
        if (from != null && d.isBefore(from)) return false;
        if (to != null && d.isAfter(to)) return false;
        return true;
    }

    public static DateRange empty() {
        return new DateRange(null, null);
    }
}
