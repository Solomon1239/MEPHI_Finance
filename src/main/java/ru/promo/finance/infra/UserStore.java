package ru.promo.finance.infra;

import ru.promo.finance.core.User;

import java.io.IOException;
import java.util.List;

public interface UserStore {
    List<User> loadUsers() throws IOException;
    void saveUsers(List<User> users) throws IOException;
}
