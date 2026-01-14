package ru.promo.finance.infra;

import com.fasterxml.jackson.databind.ObjectMapper;
import ru.promo.finance.core.WalletSnapshot;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

public class JsonWalletStore implements WalletStore {

    private final ObjectMapper mapper;

    public JsonWalletStore(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public Optional<WalletSnapshot> load(String login) throws IOException {
        Path file = DataPaths.walletFile(login);
        if (!Files.exists(file)) {
            return Optional.empty();
        }
        WalletSnapshot snapshot = mapper.readValue(file.toFile(), WalletSnapshot.class);
        return Optional.of(snapshot);
    }

    @Override
    public void save(String login, WalletSnapshot snapshot) throws IOException {
        Path file = DataPaths.walletFile(login);
        Files.createDirectories(file.getParent());
        mapper.writeValue(file.toFile(), snapshot);
    }
}
