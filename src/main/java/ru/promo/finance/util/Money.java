package ru.promo.finance.util;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public final class Money {

    private static final DecimalFormat DF;

    static {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);
        symbols.setDecimalSeparator('.');
        DF = new DecimalFormat("#,##0.00", symbols);
        DF.setGroupingUsed(true);
    }

    private Money() { }

    public static String fmt(double value) {
        return DF.format(value);
    }
}
