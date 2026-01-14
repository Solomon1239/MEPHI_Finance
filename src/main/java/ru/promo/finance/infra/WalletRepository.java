package ru.promo.finance.infra;

import ru.promo.finance.core.Wallet;

import java.util.Optional;

public interface WalletRepository {
    Optional<Wallet> findByLogin(String login);
    Wallet getOrCreate(String login);
    void put(String login, Wallet wallet);
}
