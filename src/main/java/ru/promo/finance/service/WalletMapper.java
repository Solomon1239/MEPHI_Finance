package ru.promo.finance.service;

import ru.promo.finance.core.Wallet;
import ru.promo.finance.core.WalletSnapshot;

import java.util.ArrayList;
import java.util.HashMap;

public final class WalletMapper {

    private WalletMapper() { }

    public static WalletSnapshot toSnapshot(Wallet wallet) {
        WalletSnapshot snap = new WalletSnapshot();
        snap.setOperations(new ArrayList<>(wallet.getOperations()));
        snap.setBudgetsByCategory(new HashMap<>(wallet.getBudgetsByCategory()));
        return snap;
    }

    public static Wallet fromSnapshot(WalletSnapshot snap) {
        Wallet wallet = new Wallet();
        if (snap.getOperations() != null) {
            wallet.getOperations().addAll(snap.getOperations());
        }
        if (snap.getBudgetsByCategory() != null) {
            wallet.getBudgetsByCategory().putAll(snap.getBudgetsByCategory());
        }
        return wallet;
    }
}
