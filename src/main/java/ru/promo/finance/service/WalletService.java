package ru.promo.finance.service;

import ru.promo.finance.core.Operation;
import ru.promo.finance.core.OperationType;
import ru.promo.finance.core.Wallet;
import ru.promo.finance.infra.WalletRepository;
import ru.promo.finance.util.DateRange;
import ru.promo.finance.util.Validation;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Основная бизнес-логика: доходы/расходы, бюджеты, подсчёты и предупреждения.
 */
public class WalletService {

    private final WalletRepository walletRepo;
    private final WalletPersistenceService persistenceService;

    public WalletService(WalletRepository walletRepo, WalletPersistenceService persistenceService) {
        this.walletRepo = walletRepo;
        this.persistenceService = persistenceService;
    }

    public void addIncome(String login, String categoryRaw, double amount, String note) {
        String category = Validation.normalizeCategory(categoryRaw);
        Wallet wallet = walletRepo.getOrCreate(login);
        wallet.addOperation(new Operation(OperationType.INCOME, category, amount, LocalDateTime.now(), note));
    }

    public List<String> addExpense(String login, String categoryRaw, double amount, String note) {
        String category = Validation.normalizeCategory(categoryRaw);
        Wallet wallet = walletRepo.getOrCreate(login);
        wallet.addOperation(new Operation(OperationType.EXPENSE, category, amount, LocalDateTime.now(), note));

        // Возвращаем предупреждения
        return calculateBudgetWarnings(wallet, category);
    }

    public void setBudget(String login, String categoryRaw, double budget) {
        String category = Validation.normalizeCategory(categoryRaw);
        Wallet wallet = walletRepo.getOrCreate(login);
        wallet.setBudget(category, budget);
    }

    public void removeBudget(String login, String categoryRaw) {
        String category = Validation.normalizeCategory(categoryRaw);
        Wallet wallet = walletRepo.getOrCreate(login);
        wallet.removeBudget(category);
    }

    public Set<String> listCategories(String login) {
        Wallet wallet = walletRepo.getOrCreate(login);
        return wallet.getAllCategories();
    }

    public Wallet getWallet(String login) {
        return walletRepo.getOrCreate(login);
    }

    public void save(String login) throws java.io.IOException {
        persistenceService.save(login);
    }

    public StatsResult calculateStats(String login, StatsRequest request) {
        Wallet wallet = walletRepo.getOrCreate(login);
        DateRange range = request == null ? DateRange.empty() : request.getDateRange();
        Set<String> filterCategories = request == null ? null : request.getCategories();

        Set<String> allCats = wallet.getAllCategories();
        List<String> missing = new ArrayList<>();
        Set<String> effectiveFilter = null;

        if (filterCategories != null && !filterCategories.isEmpty()) {
            effectiveFilter = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
            for (String c : filterCategories) {
                if (allCats.stream().noneMatch(a -> a.equalsIgnoreCase(c))) {
                    missing.add(c);
                } else {
                    effectiveFilter.add(c);
                }
            }
        }

        List<Operation> ops = wallet.getOperations().stream()
                .filter(op -> range.contains(op.getTimestamp()))
                .collect(Collectors.toList());

        if (effectiveFilter != null && !effectiveFilter.isEmpty()) {
            Set<String> finalFilter = effectiveFilter;
            ops = ops.stream()
                    .filter(op -> finalFilter.stream().anyMatch(c -> c.equalsIgnoreCase(op.getCategory())))
                    .collect(Collectors.toList());
        }

        double totalIncome = ops.stream().filter(o -> isIncome(o.getType())).mapToDouble(Operation::getAmount).sum();
        double totalExpense = ops.stream().filter(o -> isExpense(o.getType())).mapToDouble(Operation::getAmount).sum();

        Map<String, Double> incomeByCat = sumByCategory(ops, true);
        Map<String, Double> expenseByCat = sumByCategory(ops, false);

        // Бюджеты считаем по расходным операциям типа EXPENSE (без переводов).
        Map<String, BudgetStatus> budgetStatus = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (Map.Entry<String, Double> e : wallet.getBudgetsByCategory().entrySet()) {
            String cat = e.getKey();
            double budget = e.getValue();
            double spent = ops.stream()
                    .filter(o -> o.getType() == OperationType.EXPENSE)
                    .filter(o -> o.getCategory().equalsIgnoreCase(cat))
                    .mapToDouble(Operation::getAmount)
                    .sum();
            budgetStatus.put(cat, new BudgetStatus(budget, spent));
        }

        List<String> warnings = new ArrayList<>();
        // Общая проверка
        if (totalExpense > totalIncome) {
            warnings.add("⚠ Расходы превысили доходы на " + (totalExpense - totalIncome));
        }
        // Нулевой/отрицательный баланс (по всем операциям)
        double balance = totalIncome - totalExpense;
        if (balance == 0) {
            warnings.add("ℹ Баланс равен 0");
        } else if (balance < 0) {
            warnings.add("⚠ Баланс отрицательный: " + balance);
        }

        // Предупреждения по бюджетам (в т.ч. 80%)
        for (Map.Entry<String, BudgetStatus> e : budgetStatus.entrySet()) {
            String cat = e.getKey();
            BudgetStatus bs = e.getValue();
            if (bs.getBudget() == 0) continue;
            double usedRatio = bs.getSpent() / bs.getBudget();
            if (usedRatio >= 1.0) {
                warnings.add("⚠ Превышен бюджет по категории '" + cat + "' на " + (-bs.getRemaining()));
            } else if (usedRatio >= 0.8) {
                warnings.add("⚠ Достигнуто " + Math.round(usedRatio * 100) + "% бюджета по категории '" + cat + "'");
            }
        }

        return new StatsResult(totalIncome, totalExpense, incomeByCat, expenseByCat, budgetStatus, warnings, missing);
    }

    private static boolean isIncome(OperationType t) {
        return t == OperationType.INCOME || t == OperationType.TRANSFER_IN;
    }

    private static boolean isExpense(OperationType t) {
        return t == OperationType.EXPENSE || t == OperationType.TRANSFER_OUT;
    }

    private static Map<String, Double> sumByCategory(List<Operation> ops, boolean income) {
        Map<String, Double> map = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (Operation op : ops) {
            boolean match = income ? isIncome(op.getType()) : isExpense(op.getType());
            if (!match) continue;
            map.put(op.getCategory(), map.getOrDefault(op.getCategory(), 0.0) + op.getAmount());
        }
        return map;
    }

    private List<String> calculateBudgetWarnings(Wallet wallet, String categoryJustAdded) {
        List<String> warnings = new ArrayList<>();
        Double budget = wallet.getBudgetsByCategory().get(categoryJustAdded);
        if (budget == null) return warnings;

        double spent = wallet.getOperations().stream()
                .filter(o -> o.getType() == OperationType.EXPENSE)
                .filter(o -> o.getCategory().equalsIgnoreCase(categoryJustAdded))
                .mapToDouble(Operation::getAmount)
                .sum();

        double remaining = budget - spent;
        if (budget > 0) {
            double usedRatio = spent / budget;
            if (usedRatio >= 1.0) {
                warnings.add("⚠ Превышен бюджет по категории '" + categoryJustAdded + "' на " + (-remaining));
            } else if (usedRatio >= 0.8) {
                warnings.add("⚠ Достигнуто " + Math.round(usedRatio * 100) + "% бюджета по категории '" + categoryJustAdded + "'");
            }
        }
        return warnings;
    }
}
