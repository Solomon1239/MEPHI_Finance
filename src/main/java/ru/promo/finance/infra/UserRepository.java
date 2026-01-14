package ru.promo.finance.infra;

import ru.promo.finance.core.User;

import java.util.List;
import java.util.Optional;

public interface UserRepository {
    Optional<User> findByLogin(String login);
    void add(User user);
    List<User> findAll();
}
