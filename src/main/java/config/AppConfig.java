package config;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public record AppConfig(String environment, int maxParticipants, int maxBookings) {
    public static AppConfig load(Path file) throws IOException {
        Properties p = new Properties();
        try (Reader reader = Files.newBufferedReader(file)) {
            p.load(reader);
        }
        String environment = required(p, "app.environment");
        if (!environment.equals("dev") && !environment.equals("test")) {
            throw new IllegalArgumentException("Unsupported app.environment");
        }
        return new AppConfig(environment, positive(p, "training.maxParticipants"),
                positive(p, "client.maxBookings"));
    }

    private static String required(Properties p, String key) {
        String value = p.getProperty(key, "").trim();
        if (value.isEmpty()) {
            throw new IllegalArgumentException("Missing setting: " + key);
        }
        return value;
    }

    private static int positive(Properties p, String key) {
        String value = required(p, key);
        try {
            int number = Integer.parseInt(value);
            if (number > 0) {
                return number;
            }
        } catch (NumberFormatException ignored) {
            // Report the setting name for both type and range errors.
        }
        throw new IllegalArgumentException(key + " must be a positive integer");
    }
}
