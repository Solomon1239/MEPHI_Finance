package ru.promo.finance.service;

import ru.promo.finance.core.WalletSnapshot;
import ru.promo.finance.infra.WalletStore;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

class TestWalletStore implements WalletStore {

    private final Map<String, WalletSnapshot> db = new HashMap<>();

    @Override
    public Optional<WalletSnapshot> load(String login) throws IOException {
        return Optional.ofNullable(db.get(login));
    }

    @Override
    public void save(String login, WalletSnapshot snapshot) throws IOException {
        db.put(login, snapshot);
    }
}
