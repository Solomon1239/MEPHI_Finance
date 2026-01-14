package ru.promo.finance.service;

import ru.promo.finance.core.Wallet;
import ru.promo.finance.core.WalletSnapshot;
import ru.promo.finance.infra.WalletRepository;
import ru.promo.finance.infra.WalletStore;

import java.io.IOException;
import java.util.Optional;

/**
 * Слой, который знает, как сохранять/загружать кошельки из файла.
 * В runtime всё хранится в памяти (WalletRepository),
 * а на диск мы пишем только при выходе/логауте/по команде save.
 */
public class WalletPersistenceService {

    private final WalletRepository walletRepo;
    private final WalletStore store;

    public WalletPersistenceService(WalletRepository walletRepo, WalletStore store) {
        this.walletRepo = walletRepo;
        this.store = store;
    }

    public Wallet loadOrCreate(String login) throws IOException {
        Optional<Wallet> existing = walletRepo.findByLogin(login);
        if (existing.isPresent()) return existing.get();

        Optional<WalletSnapshot> snap = store.load(login);
        Wallet wallet = snap.map(WalletMapper::fromSnapshot).orElseGet(Wallet::new);
        walletRepo.put(login, wallet);
        return wallet;
    }

    public void save(String login) throws IOException {
        Wallet wallet = walletRepo.getOrCreate(login);
        store.save(login, WalletMapper.toSnapshot(wallet));
    }
}
