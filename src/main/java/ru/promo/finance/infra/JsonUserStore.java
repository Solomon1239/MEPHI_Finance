package ru.promo.finance.infra;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import ru.promo.finance.core.User;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class JsonUserStore implements UserStore {

    private final ObjectMapper mapper;
    private final Path file;

    public JsonUserStore(ObjectMapper mapper, Path file) {
        this.mapper = mapper;
        this.file = file;
    }

    @Override
    public List<User> loadUsers() throws IOException {
        if (!Files.exists(file)) {
            return new ArrayList<>();
        }
        return mapper.readValue(file.toFile(), new TypeReference<>() {});
    }

    @Override
    public void saveUsers(List<User> users) throws IOException {
        Files.createDirectories(file.getParent());
        mapper.writeValue(file.toFile(), users);
    }
}
