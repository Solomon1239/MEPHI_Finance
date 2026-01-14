package ru.promo.finance.service;

import org.junit.jupiter.api.Test;
import ru.promo.finance.core.User;
import ru.promo.finance.infra.InMemoryUserRepository;
import ru.promo.finance.infra.InMemoryWalletRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TransferServiceTest {

    @Test
    void transferCreatesTwoOperationsAndPersists() throws Exception {
        var userRepo = new InMemoryUserRepository(List.of(
                new User("alice", "h"),
                new User("bob", "h")
        ));
        var walletRepo = new InMemoryWalletRepository();
        var store = new TestWalletStore();
        var persistence = new WalletPersistenceService(walletRepo, store);

        var ts = new TransferService(userRepo, walletRepo, persistence);
        ts.transfer("alice", "bob", 100, "test");

        var aliceWallet = walletRepo.getOrCreate("alice");
        var bobWallet = walletRepo.getOrCreate("bob");

        assertEquals(1, aliceWallet.getOperations().size());
        assertEquals(1, bobWallet.getOperations().size());

        assertEquals(ru.promo.finance.core.OperationType.TRANSFER_OUT, aliceWallet.getOperations().get(0).getType());
        assertEquals(ru.promo.finance.core.OperationType.TRANSFER_IN, bobWallet.getOperations().get(0).getType());

        // Проверяем, что save был вызван (данные появились в store)
        assertTrue(store.load("alice").isPresent());
        assertTrue(store.load("bob").isPresent());
    }

    @Test
    void cannotTransferToSelf() throws Exception {
        var userRepo = new InMemoryUserRepository(List.of(new User("alice", "h")));
        var walletRepo = new InMemoryWalletRepository();
        var store = new TestWalletStore();
        var persistence = new WalletPersistenceService(walletRepo, store);
        var ts = new TransferService(userRepo, walletRepo, persistence);

        assertThrows(IllegalArgumentException.class, () -> ts.transfer("alice", "alice", 100, null));
    }
}
