package ru.promo.finance.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import ru.promo.finance.infra.InMemoryWalletRepository;
import ru.promo.finance.infra.WalletRepository;
import ru.promo.finance.infra.JsonMapperProvider;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ExportImportServiceTest {

    @Test
    void exportImportJsonWorks() throws Exception {
        WalletRepository repo = new InMemoryWalletRepository();
        ObjectMapper mapper = JsonMapperProvider.defaultMapper();
        ExportImportService svc = new ExportImportService(repo, mapper);

        String login = "alice";
        var wallet = repo.getOrCreate(login);
        wallet.setBudget("Еда", 1000);
        wallet.addOperation(new ru.promo.finance.core.Operation(
                ru.promo.finance.core.OperationType.INCOME, "Зарплата", 100, java.time.LocalDateTime.now(), null
        ));

        Path tmp = Files.createTempFile("wallet", ".json");
        svc.exportWalletJson(login, tmp);

        // Сбросим кошелёк и импортируем обратно
        repo.put(login, new ru.promo.finance.core.Wallet());
        svc.importWalletJson(login, tmp);

        var imported = repo.getOrCreate(login);
        assertEquals(1, imported.getOperations().size());
        assertEquals(1000, imported.getBudgetsByCategory().get("Еда"), 0.001);
    }

    @Test
    void exportImportCsvWorks() throws Exception {
        WalletRepository repo = new InMemoryWalletRepository();
        ObjectMapper mapper = JsonMapperProvider.defaultMapper();
        ExportImportService svc = new ExportImportService(repo, mapper);

        String login = "alice";
        var wallet = repo.getOrCreate(login);
        wallet.setBudget("Коммунальные услуги", 2500);
        wallet.addOperation(new ru.promo.finance.core.Operation(
                ru.promo.finance.core.OperationType.EXPENSE, "Еда", 10, java.time.LocalDateTime.now(), "note, with comma"
        ));

        Path tmp = Files.createTempFile("wallet", ".csv");
        svc.exportWalletCsv(login, tmp);

        repo.put(login, new ru.promo.finance.core.Wallet());
        svc.importWalletCsv(login, tmp);

        var imported = repo.getOrCreate(login);
        assertEquals(1, imported.getOperations().size());
        assertEquals(2500, imported.getBudgetsByCategory().get("Коммунальные услуги"), 0.001);
        assertEquals("note, with comma", imported.getOperations().get(0).getNote());
    }
}
