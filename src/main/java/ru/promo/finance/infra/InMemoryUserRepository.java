package ru.promo.finance.infra;

import ru.promo.finance.core.User;

import java.util.*;

public class InMemoryUserRepository implements UserRepository {

    private final Map<String, User> usersByLogin = new HashMap<>();

    public InMemoryUserRepository(List<User> initial) {
        if (initial != null) {
            for (User u : initial) {
                usersByLogin.put(u.getLogin(), u);
            }
        }
    }

    @Override
    public Optional<User> findByLogin(String login) {
        return Optional.ofNullable(usersByLogin.get(login));
    }

    @Override
    public void add(User user) {
        usersByLogin.put(user.getLogin(), user);
    }

    @Override
    public List<User> findAll() {
        return new ArrayList<>(usersByLogin.values());
    }
}
