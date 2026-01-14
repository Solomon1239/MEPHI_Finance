package ru.promo.finance.service;

import ru.promo.finance.core.Operation;
import ru.promo.finance.core.OperationType;
import ru.promo.finance.core.Wallet;
import ru.promo.finance.infra.UserRepository;
import ru.promo.finance.infra.WalletRepository;

import java.time.LocalDateTime;

/**
 * Перевод между пользователями.
 * У отправителя фиксируем расход, у получателя - доход.
 */
public class TransferService {

    private final UserRepository userRepo;
    private final WalletRepository walletRepo;
    private final WalletPersistenceService persistenceService;

    public TransferService(UserRepository userRepo, WalletRepository walletRepo, WalletPersistenceService persistenceService) {
        this.userRepo = userRepo;
        this.walletRepo = walletRepo;
        this.persistenceService = persistenceService;
    }

    public void transfer(String fromLogin, String toLogin, double amount, String note) throws java.io.IOException {
        if (fromLogin.equalsIgnoreCase(toLogin)) {
            throw new IllegalArgumentException("Нельзя переводить самому себе");
        }
        userRepo.findByLogin(toLogin).orElseThrow(() ->
                new IllegalArgumentException("Получатель не найден: " + toLogin));

        // Убедимся, что кошельки загружены (если получатель ещё не логинился в этом запуске)
        persistenceService.loadOrCreate(fromLogin);
        persistenceService.loadOrCreate(toLogin);

        Wallet from = walletRepo.getOrCreate(fromLogin);
        Wallet to = walletRepo.getOrCreate(toLogin);

        String catOut = "Перевод -> " + toLogin;
        String catIn = "Перевод <- " + fromLogin;

        from.addOperation(new Operation(OperationType.TRANSFER_OUT, catOut, amount, LocalDateTime.now(),
                note == null ? null : ("to:" + toLogin + " " + note)));
        to.addOperation(new Operation(OperationType.TRANSFER_IN, catIn, amount, LocalDateTime.now(),
                note == null ? null : ("from:" + fromLogin + " " + note)));

        // Сразу сохраняем обоих, чтобы перевод не потерялся
        persistenceService.save(fromLogin);
        persistenceService.save(toLogin);
    }
}
