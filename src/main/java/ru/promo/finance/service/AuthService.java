package ru.promo.finance.service;

import ru.promo.finance.core.User;
import ru.promo.finance.infra.UserRepository;
import ru.promo.finance.infra.UserStore;
import ru.promo.finance.util.PasswordHasher;
import ru.promo.finance.util.Validation;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * Регистрация/вход/выход.
 * После login мы загружаем кошелёк пользователя (WalletPersistenceService).
 */
public class AuthService {

    private final UserRepository userRepo;
    private final UserStore userStore;
    private final WalletPersistenceService walletPersistence;

    private User currentUser;

    public AuthService(UserRepository userRepo, UserStore userStore, WalletPersistenceService walletPersistence) {
        this.userRepo = userRepo;
        this.userStore = userStore;
        this.walletPersistence = walletPersistence;
    }

    public Optional<User> getCurrentUser() {
        return Optional.ofNullable(currentUser);
    }

    public boolean isAuthenticated() {
        return currentUser != null;
    }

    public void bootstrapLoadUsers() throws IOException {
        List<User> users = userStore.loadUsers();
        // userRepo уже создан на основе initial списка, поэтому тут ничего.
        // Метод оставлен для симметрии и возможных расширений.
    }

    public void register(String loginRaw, String passwordRaw) throws IOException {
        String login = Validation.normalizeLogin(loginRaw);
        String pwd = Validation.requirePassword(passwordRaw);

        if (userRepo.findByLogin(login).isPresent()) {
            throw new IllegalArgumentException("Пользователь с логином '" + login + "' уже существует");
        }

        User user = new User(login, PasswordHasher.sha256(pwd));
        userRepo.add(user);
        userStore.saveUsers(userRepo.findAll());
    }

    public void login(String loginRaw, String passwordRaw) throws IOException {
        String login = Validation.normalizeLogin(loginRaw);
        String pwd = Validation.requirePassword(passwordRaw);

        User user = userRepo.findByLogin(login)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден: " + login));

        String hash = PasswordHasher.sha256(pwd);
        if (!hash.equals(user.getPasswordHash())) {
            throw new IllegalArgumentException("Неверный пароль");
        }

        currentUser = user;
        walletPersistence.loadOrCreate(login);
    }

    public void logout() throws IOException {
        if (currentUser == null) return;
        walletPersistence.save(currentUser.getLogin());
        currentUser = null;
    }
}
