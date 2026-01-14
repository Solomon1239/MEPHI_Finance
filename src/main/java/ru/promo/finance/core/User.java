package ru.promo.finance.core;

import java.util.Objects;

public class User {

    private String login;
    private String passwordHash;

    // Для Jackson
    public User() { }

    public User(String login, String passwordHash) {
        this.login = Objects.requireNonNull(login, "login");
        this.passwordHash = Objects.requireNonNull(passwordHash, "passwordHash");
    }

    public String getLogin() {
        return login;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }
}
