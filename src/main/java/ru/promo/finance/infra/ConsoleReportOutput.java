package ru.promo.finance.infra;

import java.io.IOException;

public class ConsoleReportOutput implements ReportOutput {

    @Override
    public void write(String text) throws IOException {
        System.out.println(text);
    }

    @Override
    public String description() {
        return "консоль";
    }
}
