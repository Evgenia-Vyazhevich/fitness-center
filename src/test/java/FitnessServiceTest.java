import io.micrometer.prometheusmetrics.PrometheusConfig;
import io.micrometer.prometheusmetrics.PrometheusMeterRegistry;
import model.Client;
import model.Trainer;
import model.Training;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import repository.InMemoryTrainingRepository;
import repository.TrainingRepository;
import service.FitnessService;

import static org.junit.jupiter.api.Assertions.*;

class FitnessServiceTest {
    private FitnessService service;

    @BeforeEach
    void setUp() {
        Trainer trainer = new Trainer(1, "Женя Вяжевич");
        Training training = new Training(1, "Йога", trainer, 2);

        TrainingRepository repository = new InMemoryTrainingRepository();
        repository.save(training);

        service = new FitnessService(repository);
    }

    @Test
    void shouldExportEnrollmentOutcomes() {
        TrainingRepository repository = new InMemoryTrainingRepository();
        repository.save(new Training(1, "Йога", new Trainer(1, "Тренер"), 2));
        PrometheusMeterRegistry registry =
                new PrometheusMeterRegistry(PrometheusConfig.DEFAULT);
        try {
            FitnessService monitored = new FitnessService(repository, registry);
            assertTrue(registry.scrape().contains("application_operations_total 0.0"));
            assertTrue(monitored.enrollClient(1, new Client(1, "Первый")));
            assertTrue(monitored.enrollClient(1, new Client(2, "Второй")));
            assertFalse(monitored.enrollClient(1, new Client(3, "Третий")));

            String scrape = registry.scrape("text/plain");
            assertTrue(scrape.contains("application_operations_total 3.0"));
            assertTrue(scrape.contains("application_operations_success_total 2.0"));
            assertTrue(scrape.contains("application_operations_error_total 1.0"));
            assertTrue(scrape.contains("fitness_training_enrollments_total{outcome=\"full\"} 1.0"));
        } finally {
            registry.close();
        }
    }

    @Test
    void shouldEnrollClientSuccessfully() {
        Client client = new Client(1, "Женя");

        boolean result = service.enrollClient(1, client);

        assertTrue(result);
        assertEquals(1, service.getParticipantsCount(1));
    }

    @Test
    void shouldNotEnrollSameClientTwice() {
        Client client = new Client(1, "Женя");

        assertTrue(service.enrollClient(1, client));
        assertFalse(service.enrollClient(1, client));
        assertEquals(1, service.getParticipantsCount(1));
    }

    @Test
    void shouldNotEnrollClientWhenTrainingIsFull() {
        Client client1 = new Client(1, "Женя");
        Client client2 = new Client(2, "Юля");
        Client client3 = new Client(3, "Елена");//new

        assertTrue(service.enrollClient(1, client1));
        assertTrue(service.enrollClient(1, client2));

        assertFalse(service.enrollClient(1, client3));
        assertEquals(2, service.getParticipantsCount(1));
    }

    @Test
    void shouldThrowExceptionWhenTrainingNotFound() {

        Client client = new Client(1, "Женя");

        assertThrows(
                IllegalArgumentException.class,
                () -> service.enrollClient(999, client)
        );
    }


    @Test
    void shouldEnrollDifferentClientsAndUpdateParticipantsCount() {
        Client client1 = new Client(1, "Женя");
        Client client2 = new Client(2, "Юля");

        assertTrue(service.enrollClient(1, client1));
        assertTrue(service.enrollClient(1, client2));

        assertEquals(2, service.getParticipantsCount(1));
    }
}
