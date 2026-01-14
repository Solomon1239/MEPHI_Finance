package ru.promo.finance.infra;

import ru.promo.finance.core.Wallet;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryWalletRepository implements WalletRepository {

    private final Map<String, Wallet> walletsByLogin = new HashMap<>();

    @Override
    public Optional<Wallet> findByLogin(String login) {
        return Optional.ofNullable(walletsByLogin.get(login));
    }

    @Override
    public Wallet getOrCreate(String login) {
        return walletsByLogin.computeIfAbsent(login, k -> new Wallet());
    }

    @Override
    public void put(String login, Wallet wallet) {
        walletsByLogin.put(login, wallet);
    }
}
