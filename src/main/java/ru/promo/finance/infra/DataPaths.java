package ru.promo.finance.infra;

import java.nio.file.Path;

/**
 * Где храним файлы. По умолчанию - папка ./data рядом с запуском приложения.
 */
public final class DataPaths {

    private DataPaths() { }

    public static Path dataDir() {
        return Path.of("data");
    }

    public static Path usersFile() {
        return dataDir().resolve("users.json");
    }

    public static Path walletFile(String login) {
        // login уже нормализован (латиница/цифры/._-)
        return dataDir().resolve("wallet_" + login + ".json");
    }
}
