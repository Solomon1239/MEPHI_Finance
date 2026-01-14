package ru.promo.finance.infra;

import java.io.IOException;

public interface ReportOutput {
    void write(String text) throws IOException;
    String description();
}
