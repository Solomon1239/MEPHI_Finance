package ru.promo.finance.infra;

import ru.promo.finance.core.WalletSnapshot;

import java.io.IOException;
import java.util.Optional;

public interface WalletStore {
    Optional<WalletSnapshot> load(String login) throws IOException;
    void save(String login, WalletSnapshot snapshot) throws IOException;
}
