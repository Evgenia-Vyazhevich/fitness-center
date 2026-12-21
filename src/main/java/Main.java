import java.io.IOException;
import java.util.Arrays;
import java.nio.file.Path;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import io.micrometer.prometheusmetrics.PrometheusConfig;
import io.micrometer.prometheusmetrics.PrometheusMeterRegistry;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import config.AppConfig;
import model.Client;
import model.Trainer;
import model.Training;
import repository.InMemoryTrainingRepository;
import repository.TrainingRepository;
import service.FitnessService;

public class Main {
    private static final Logger LOGGER = LoggerFactory.getLogger(Main.class);
    public static void main(String[] args) throws IOException {
        String path = System.getProperty("fitness.config", "config/dev.properties");
        AppConfig config;
        try {
            config = AppConfig.load(Path.of(path));
            String selected = System.getenv("FITNESS_ENV");
            if (selected != null && !selected.equals(config.environment())) {
                throw new IllegalArgumentException("Selected environment does not match file");
            }
        } catch (IOException | IllegalArgumentException ex) {
            LOGGER.error("Configuration rejected ({}): {}", path, ex.getMessage());
            System.exit(2);
            return;
        }
        int maxParticipants = config.maxParticipants();
        LOGGER.info("Loaded {}: participants={}, active bookings per client={}",
                config.environment(), maxParticipants, config.maxBookings());
        if (Arrays.asList(args).contains("--check-config")) {
            return;
        }

        Trainer trainer = new Trainer(1, "Женя");
        Training training = new Training(
                1,
                "Силовая тренировка",
                trainer,
                maxParticipants
        );

        TrainingRepository repository = new InMemoryTrainingRepository();
        repository.save(training);

        if (Arrays.asList(args).contains("--monitor")) {
            PrometheusMeterRegistry registry =
                    new PrometheusMeterRegistry(PrometheusConfig.DEFAULT);
            MonitoringServer.start(new FitnessService(repository, registry,
                    config.maxBookings()), registry);
            LOGGER.info("Metrics endpoint started on port {}",
                    Integer.getInteger("fitness.port", 8081));
            return;
        }

        repository.save(new Training(2, "Yoga", trainer, maxParticipants));
        FitnessService service = new FitnessService(repository, new SimpleMeterRegistry(),
                config.maxBookings());

        Client client1 = new Client(1, "Женя");
        Client client2 = new Client(2, "Юля");
        Client client3 = new Client(3, "Елена");

        LOGGER.info("{}", "Запись Жени: " + service.enrollClient(1, client1));
        LOGGER.info("{}", "Запись Юли: " + service.enrollClient(1, client2));
        LOGGER.info("{}", "Запись Елены: " + service.enrollClient(1, client3));
        LOGGER.info("{}", "Количество участников: " + service.getParticipantsCount(1));
        LOGGER.info("Same client, second training: {}", service.enrollClient(2, client1));
        if (Arrays.asList(args).contains("--admin-demo")) {
            LOGGER.info("Administrative cancellation: {}",
                    service.cancelAsAdmin(1, client1.getId(),
                            System.getenv("FITNESS_ADMIN_TOKEN")));
        }
    }
}

