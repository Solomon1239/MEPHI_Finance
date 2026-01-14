package ru.promo.finance.service;

import org.junit.jupiter.api.Test;
import ru.promo.finance.infra.InMemoryWalletRepository;
import ru.promo.finance.infra.WalletRepository;

import java.time.LocalDate;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class WalletServiceTest {

    private WalletService newService() {
        WalletRepository repo = new InMemoryWalletRepository();
        WalletPersistenceService ps = new WalletPersistenceService(repo, new TestWalletStore());
        return new WalletService(repo, ps);
    }

    @Test
    void statsTotalsWork() {
        WalletService s = newService();
        String login = "alice";

        s.addIncome(login, "Зарплата", 20000, null);
        s.addIncome(login, "Бонус", 3000, null);

        s.addExpense(login, "Еда", 300, null);
        s.addExpense(login, "Еда", 500, null);

        StatsResult r = s.calculateStats(login, new StatsRequest(null, new ru.promo.finance.util.DateRange(null, null)));
        assertEquals(23000, r.getTotalIncome(), 0.001);
        assertEquals(800, r.getTotalExpense(), 0.001);
    }

    @Test
    void statsByCategorySums() {
        WalletService s = newService();
        String login = "alice";
        s.addIncome(login, "Зарплата", 100, null);
        s.addIncome(login, "Зарплата", 50, null);
        s.addExpense(login, "Еда", 10, null);

        StatsResult r = s.calculateStats(login, new StatsRequest(null, ru.promo.finance.util.DateRange.empty()));
        assertEquals(150, r.getIncomeByCategory().get("Зарплата"), 0.001);
        assertEquals(10, r.getExpenseByCategory().get("Еда"), 0.001);
    }

    @Test
    void missingCategoriesReported() {
        WalletService s = newService();
        String login = "alice";
        s.addExpense(login, "Еда", 10, null);

        StatsResult r = s.calculateStats(login,
                new StatsRequest(Set.of("Еда", "НетТакой"), ru.promo.finance.util.DateRange.empty()));
        assertTrue(r.getMissingCategories().contains("НетТакой"));
    }

    @Test
    void warnsWhenExpensesMoreThanIncome() {
        WalletService s = newService();
        String login = "alice";
        s.addIncome(login, "Зарплата", 100, null);
        s.addExpense(login, "Еда", 200, null);

        StatsResult r = s.calculateStats(login, new StatsRequest(null, ru.promo.finance.util.DateRange.empty()));
        assertTrue(r.getWarnings().stream().anyMatch(w -> w.contains("Расходы превысили доходы")));
    }

    @Test
    void budgetWarningAt80Percent() {
        WalletRepository repo = new InMemoryWalletRepository();
        WalletPersistenceService ps = new WalletPersistenceService(repo, new TestWalletStore());
        WalletService s = new WalletService(repo, ps);
        String login = "alice";

        s.setBudget(login, "Еда", 1000);
        // 800/1000 => 80%
        var warnings = s.addExpense(login, "Еда", 800, null);
        assertTrue(warnings.stream().anyMatch(w -> w.contains("80")));
    }

    @Test
    void budgetWarningWhenExceeded() {
        WalletRepository repo = new InMemoryWalletRepository();
        WalletPersistenceService ps = new WalletPersistenceService(repo, new TestWalletStore());
        WalletService s = new WalletService(repo, ps);
        String login = "alice";

        s.setBudget(login, "Еда", 1000);
        var warnings = s.addExpense(login, "Еда", 1200, null);
        assertTrue(warnings.stream().anyMatch(w -> w.contains("Превышен бюджет")));
    }

    @Test
    void dateRangeFiltersOperations() {
        WalletService s = newService();
        String login = "alice";
        s.addIncome(login, "Зарплата", 100, null);

        // Добавим вручную старую операцию через wallet
        var wallet = s.getWallet(login);
        wallet.addOperation(new ru.promo.finance.core.Operation(
                ru.promo.finance.core.OperationType.INCOME, "Старое", 100,
                java.time.LocalDateTime.now().minusDays(10), null
        ));

        var r = s.calculateStats(login,
                new StatsRequest(null, new ru.promo.finance.util.DateRange(LocalDate.now().minusDays(1), LocalDate.now())));
        assertNull(r.getIncomeByCategory().get("Старое"));
    }
}
