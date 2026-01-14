package ru.promo.finance.app;

import com.fasterxml.jackson.databind.ObjectMapper;
import ru.promo.finance.infra.*;
import ru.promo.finance.service.*;
import ru.promo.finance.util.CommandTokenizer;
import ru.promo.finance.util.DateRange;
import ru.promo.finance.util.Validation;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.*;

/**
 * CLI-приложение: читает команды в цикле, вызывает сервисы.
 */
public class ConsoleApp {

    private final Scanner scanner = new Scanner(System.in);

    private final ObjectMapper mapper = JsonMapperProvider.defaultMapper();

    private final UserStore userStore = new JsonUserStore(mapper, DataPaths.usersFile());
    private final WalletStore walletStore = new JsonWalletStore(mapper);

    private final UserRepository userRepo;
    private final WalletRepository walletRepo = new InMemoryWalletRepository();

    private final WalletPersistenceService walletPersistence;
    private final AuthService authService;
    private final WalletService walletService;
    private final TransferService transferService;
    private final ExportImportService exportImportService;
    private final ReportService reportService = new ReportService();

    private ReportOutput reportOutput = new ConsoleReportOutput();

    public ConsoleApp() {
        // ✅ ВАЖНО: присваиваем final-полю userRepo РОВНО ОДИН РАЗ
        UserRepository repo;
        try {
            List<ru.promo.finance.core.User> users = userStore.loadUsers();
            repo = new InMemoryUserRepository(users);
        } catch (IOException e) {
            // Если не можем прочитать пользователей - стартуем с пустого списка
            System.out.println("⚠ Не удалось прочитать файл пользователей, стартуем с пустой базы: " + e.getMessage());
            repo = new InMemoryUserRepository(List.of());
        }
        this.userRepo = repo;

        this.walletPersistence = new WalletPersistenceService(walletRepo, walletStore);
        this.authService = new AuthService(userRepo, userStore, walletPersistence);
        this.walletService = new WalletService(walletRepo, walletPersistence);
        this.transferService = new TransferService(userRepo, walletRepo, walletPersistence);
        this.exportImportService = new ExportImportService(walletRepo, mapper);
    }

    public void run() {
        System.out.println("Personal Finance CLI (Java) — введите help для списка команд.");
        while (true) {
            try {
                System.out.print(prompt());
                String line = scanner.nextLine();
                List<String> tokens = CommandTokenizer.tokenize(line);
                if (tokens.isEmpty())
                    continue;

                String cmd = tokens.get(0).toLowerCase(Locale.ROOT);

                if (cmd.equals("exit") || cmd.equals("quit")) {
                    handleExit();
                    System.out.println("Пока!");
                    return;
                }

                dispatch(tokens);
            } catch (NoSuchElementException e) {
                // Ctrl+D
                try {
                    handleExit();
                } catch (IOException ignore) {
                }
                System.out.println("\nПока!");
                return;
            } catch (Exception e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }

    private String prompt() {
        return authService.getCurrentUser()
                .map(u -> u.getLogin() + "> ")
                .orElse("> ");
    }

    private void dispatch(List<String> t) throws IOException {
        String cmd = t.get(0).toLowerCase(Locale.ROOT);

        switch (cmd) {
            case "help" -> printHelp();
            case "register" -> cmdRegister(t);
            case "login" -> cmdLogin(t);
            case "logout" -> cmdLogout();
            case "whoami" -> cmdWhoAmI();
            case "add-income" -> cmdAddIncome(t);
            case "add-expense" -> cmdAddExpense(t);
            case "set-budget" -> cmdSetBudget(t);
            case "remove-budget" -> cmdRemoveBudget(t);
            case "categories" -> cmdCategories();
            case "stats" -> cmdStats(t);
            case "output" -> cmdOutput(t);
            case "save" -> cmdSave();
            case "transfer" -> cmdTransfer(t);
            case "export" -> cmdExport(t);
            case "import" -> cmdImport(t);
            default -> System.out.println("Неизвестная команда. Введите help.");
        }
    }

    private void requireAuth() {
        if (!authService.isAuthenticated()) {
            throw new IllegalStateException("Сначала выполните login");
        }
    }

    private String currentLogin() {
        return authService.getCurrentUser().orElseThrow().getLogin();
    }

    private void printHelp() {
        String help = ""
                + "Доступные команды:\n\n"
                + "help\n"
                + "  - показать справку\n\n"
                + "register <login> <password>\n"
                + "  - регистрация (логин: 3-32 символа a-z0-9._-)\n\n"
                + "login <login> <password>\n"
                + "  - вход. При входе кошелёк подгружается из файла\n\n"
                + "logout\n"
                + "  - выход из аккаунта (кошелёк сохраняется)\n\n"
                + "whoami\n"
                + "  - показать текущего пользователя\n\n"
                + "add-income <category> <amount> [note]\n"
                + "  - добавить доход. category можно в кавычках, например \"Зарплата\"\n\n"
                + "add-expense <category> <amount> [note]\n"
                + "  - добавить расход. Если есть бюджет по категории — покажем предупреждения\n\n"
                + "set-budget <category> <amount>\n"
                + "  - установить/изменить бюджет для категории расходов\n\n"
                + "remove-budget <category>\n"
                + "  - удалить бюджет у категории\n\n"
                + "categories\n"
                + "  - список всех категорий (из операций и бюджетов)\n\n"
                + "stats [--cat <category>]... [--from YYYY-MM-DD] [--to YYYY-MM-DD]\n"
                + "  - статистика по всем операциям\n"
                + "  - примеры:\n"
                + "      stats\n"
                + "      stats --cat Еда --cat \"Коммунальные услуги\"\n"
                + "      stats --from 2026-01-01 --to 2026-01-31\n"
                + "      stats --cat Еда --from 2026-01-01\n\n"
                + "output console\n"
                + "output file <path>\n"
                + "  - куда печатать отчёты (stats). По умолчанию console.\n\n"
                + "export wallet json <path>\n"
                + "export wallet csv <path>\n"
                + "  - экспорт снимка кошелька\n\n"
                + "import wallet json <path>\n"
                + "import wallet csv <path>\n"
                + "  - импорт снимка кошелька (перезаписывает текущий кошелёк в памяти)\n\n"
                + "transfer <toLogin> <amount> [note]\n"
                + "  - перевод другому пользователю (фиксирует расход/доход)\n\n"
                + "save\n"
                + "  - принудительно сохранить кошелёк текущего пользователя\n\n"
                + "exit\n"
                + "  - сохранить (если нужно) и выйти\n";
        System.out.println(help);
    }

    private void cmdRegister(List<String> t) throws IOException {
        if (t.size() < 3)
            throw new IllegalArgumentException("Использование: register <login> <password>");
        authService.register(t.get(1), t.get(2));
        System.out.println("✅ Пользователь зарегистрирован: " + Validation.normalizeLogin(t.get(1)));
    }

    private void cmdLogin(List<String> t) throws IOException {
        if (t.size() < 3)
            throw new IllegalArgumentException("Использование: login <login> <password>");
        authService.login(t.get(1), t.get(2));
        System.out.println("✅ Вход выполнен. Кошелёк загружен.");
    }

    private void cmdLogout() throws IOException {
        requireAuth();
        authService.logout();
        System.out.println("✅ Вы вышли из аккаунта. Данные сохранены.");
    }

    private void cmdWhoAmI() {
        if (!authService.isAuthenticated()) {
            System.out.println("Вы не авторизованы.");
        } else {
            System.out.println("Текущий пользователь: " + currentLogin());
        }
    }

    private void cmdAddIncome(List<String> t) {
        requireAuth();
        if (t.size() < 3)
            throw new IllegalArgumentException("Использование: add-income <category> <amount> [note]");
        String category = t.get(1);
        double amount = Validation.requirePositiveAmount(t.get(2), "Сумма");
        String note = t.size() >= 4 ? joinFrom(t, 3) : null;

        walletService.addIncome(currentLogin(), category, amount, note);
        System.out.println("✅ Доход добавлен.");
    }

    private void cmdAddExpense(List<String> t) {
        requireAuth();
        if (t.size() < 3)
            throw new IllegalArgumentException("Использование: add-expense <category> <amount> [note]");
        String category = t.get(1);
        double amount = Validation.requirePositiveAmount(t.get(2), "Сумма");
        String note = t.size() >= 4 ? joinFrom(t, 3) : null;

        List<String> warnings = walletService.addExpense(currentLogin(), category, amount, note);
        System.out.println("✅ Расход добавлен.");
        for (String w : warnings) {
            System.out.println(w);
        }
    }

    private void cmdSetBudget(List<String> t) {
        requireAuth();
        if (t.size() < 3)
            throw new IllegalArgumentException("Использование: set-budget <category> <amount>");
        String category = t.get(1);
        double budget = Validation.requireNonNegativeAmount(t.get(2), "Бюджет");
        walletService.setBudget(currentLogin(), category, budget);
        System.out.println("✅ Бюджет установлен.");
    }

    private void cmdRemoveBudget(List<String> t) {
        requireAuth();
        if (t.size() < 2)
            throw new IllegalArgumentException("Использование: remove-budget <category>");
        walletService.removeBudget(currentLogin(), t.get(1));
        System.out.println("✅ Бюджет удалён (если был).");
    }

    private void cmdCategories() {
        requireAuth();
        Set<String> cats = walletService.listCategories(currentLogin());
        if (cats.isEmpty()) {
            System.out.println("(пока нет категорий)");
            return;
        }
        System.out.println("Категории:");
        for (String c : cats) {
            System.out.println("- " + c);
        }
    }

    private void cmdStats(List<String> t) throws IOException {
        requireAuth();

        Set<String> cats = new LinkedHashSet<>();
        LocalDate from = null;
        LocalDate to = null;

        for (int i = 1; i < t.size(); i++) {
            String token = t.get(i);
            if (token.equalsIgnoreCase("--cat")) {
                if (i + 1 >= t.size())
                    throw new IllegalArgumentException("После --cat должна быть категория");
                cats.add(t.get(++i));
            } else if (token.equalsIgnoreCase("--from")) {
                if (i + 1 >= t.size())
                    throw new IllegalArgumentException("После --from должна быть дата");
                from = Validation.parseDateOrThrow(t.get(++i), "Дата from");
            } else if (token.equalsIgnoreCase("--to")) {
                if (i + 1 >= t.size())
                    throw new IllegalArgumentException("После --to должна быть дата");
                to = Validation.parseDateOrThrow(t.get(++i), "Дата to");
            } else {
                throw new IllegalArgumentException("Неизвестный параметр stats: " + token);
            }
        }

        StatsRequest req = new StatsRequest(cats.isEmpty() ? null : cats, new DateRange(from, to));
        StatsResult result = walletService.calculateStats(currentLogin(), req);
        String report = reportService.buildStatsReport(result);

        reportOutput.write(report);
        if (!(reportOutput instanceof ConsoleReportOutput)) {
            System.out.println("✅ Отчёт записан в " + reportOutput.description());
        }
    }

    private void cmdOutput(List<String> t) {
        if (t.size() < 2)
            throw new IllegalArgumentException("Использование: output console | output file <path>");
        String mode = t.get(1).toLowerCase(Locale.ROOT);
        if (mode.equals("console")) {
            reportOutput = new ConsoleReportOutput();
            System.out.println("✅ Вывод отчётов: консоль");
        } else if (mode.equals("file")) {
            if (t.size() < 3)
                throw new IllegalArgumentException("Использование: output file <path>");
            Path file = Path.of(t.get(2));
            reportOutput = new FileReportOutput(file);
            System.out.println("✅ Вывод отчётов: " + reportOutput.description());
        } else {
            throw new IllegalArgumentException("Неизвестный режим output: " + mode);
        }
    }

    private void cmdSave() throws IOException {
        requireAuth();
        walletService.save(currentLogin());
        System.out.println("✅ Кошелёк сохранён в файл.");
    }

    private void cmdTransfer(List<String> t) throws IOException {
        requireAuth();
        if (t.size() < 3)
            throw new IllegalArgumentException("Использование: transfer <toLogin> <amount> [note]");
        String toLogin = Validation.normalizeLogin(t.get(1));
        double amount = Validation.requirePositiveAmount(t.get(2), "Сумма");
        String note = t.size() >= 4 ? joinFrom(t, 3) : null;
        transferService.transfer(currentLogin(), toLogin, amount, note);
        System.out.println("✅ Перевод выполнен.");
    }

    private void cmdExport(List<String> t) throws IOException {
        requireAuth();
        if (t.size() < 4) {
            throw new IllegalArgumentException("Использование: export wallet json|csv <path>");
        }
        String what = t.get(1).toLowerCase(Locale.ROOT);
        String format = t.get(2).toLowerCase(Locale.ROOT);
        Path file = Path.of(t.get(3));

        if (!what.equals("wallet")) {
            throw new IllegalArgumentException("Пока поддерживается только: export wallet ...");
        }

        if (format.equals("json")) {
            exportImportService.exportWalletJson(currentLogin(), file);
        } else if (format.equals("csv")) {
            exportImportService.exportWalletCsv(currentLogin(), file);
        } else {
            throw new IllegalArgumentException("Формат должен быть json или csv");
        }
        System.out.println("✅ Экспорт выполнен: " + file.toAbsolutePath());
    }

    private void cmdImport(List<String> t) throws IOException {
        requireAuth();
        if (t.size() < 4) {
            throw new IllegalArgumentException("Использование: import wallet json|csv <path>");
        }
        String what = t.get(1).toLowerCase(Locale.ROOT);
        String format = t.get(2).toLowerCase(Locale.ROOT);
        Path file = Path.of(t.get(3));

        if (!what.equals("wallet")) {
            throw new IllegalArgumentException("Пока поддерживается только: import wallet ...");
        }

        if (format.equals("json")) {
            exportImportService.importWalletJson(currentLogin(), file);
        } else if (format.equals("csv")) {
            exportImportService.importWalletCsv(currentLogin(), file);
        } else {
            throw new IllegalArgumentException("Формат должен быть json или csv");
        }
        System.out.println("✅ Импорт выполнен (кошелёк в памяти перезаписан). Рекомендуется выполнить save.");
    }

    private void handleExit() throws IOException {
        if (authService.isAuthenticated()) {
            authService.logout();
        }
    }

    private static String joinFrom(List<String> t, int startIndex) {
        StringBuilder sb = new StringBuilder();
        for (int i = startIndex; i < t.size(); i++) {
            if (i > startIndex)
                sb.append(' ');
            sb.append(t.get(i));
        }
        return sb.toString();
    }
}
