package ru.promo.finance.infra;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Пишет отчёт в файл. Каждый вызов write() перезаписывает файл
 * (так удобнее для "снимка" состояния).
 */
public class FileReportOutput implements ReportOutput {

    private final Path file;

    public FileReportOutput(Path file) {
        this.file = file;
    }

    @Override
    public void write(String text) throws IOException {
        if (file.getParent() != null) {
            Files.createDirectories(file.getParent());
        }
        Files.writeString(file, text, StandardCharsets.UTF_8);
    }

    @Override
    public String description() {
        return "файл: " + file.toAbsolutePath();
    }

    public Path getFile() {
        return file;
    }
}
