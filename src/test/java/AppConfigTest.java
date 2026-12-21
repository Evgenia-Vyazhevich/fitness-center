import config.AppConfig;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.*;

class AppConfigTest {
    @TempDir Path directory;

    @Test
    void loadsBothEnvironments() throws IOException {
        assertEquals(new AppConfig("dev", 2, 1), AppConfig.load(Path.of("config/dev.properties")));
        assertEquals(new AppConfig("test", 3, 2), 
                AppConfig.load(Path.of("config/test.properties")));
    }

    @Test
    void rejectsBrokenSettings() throws IOException {
        Path file = directory.resolve("invalid.properties");
        assertThrows(IOException.class, () -> AppConfig.load(file));
        for (String[] values : new String[][] {
                {"dev", "", "1"}, {"dev", "many", "1"}, {"dev", "0", "1"},
                {"test", "1", "-1"}, {"prod", "1", "1"}}) {
            String content = "app.environment=" + values[0] + "\nclient.maxBookings=" + values[2];
            if (!values[1].isEmpty()) {
                content += "\ntraining.maxParticipants=" + values[1];
            }
            Files.writeString(file, content);
            assertThrows(IllegalArgumentException.class, () -> AppConfig.load(file));
        }
    }
}
