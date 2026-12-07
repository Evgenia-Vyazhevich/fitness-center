package service;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import model.Client;
import model.Training;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import repository.TrainingRepository;

public class FitnessService { 
    private static final Logger LOGGER = LoggerFactory.getLogger(FitnessService.class);
    private final TrainingRepository trainingRepository;
    private final EnrollmentMetrics metrics;

    public FitnessService(TrainingRepository trainingRepository) {
        this(trainingRepository, new SimpleMeterRegistry());
    }

    public FitnessService(TrainingRepository trainingRepository, MeterRegistry registry) {
        this.trainingRepository = trainingRepository;
        this.metrics = new EnrollmentMetrics(registry);
    }

    public boolean enrollClient(int trainingId, Client client) {
        try {
            Training training = trainingRepository.findById(trainingId);
            if (training == null) {
                throw new IllegalArgumentException("Тренировка не найдена");
            }

            boolean enrolled = training.addParticipant(client);
            boolean trainingFull = training.getParticipantsCount() >= training.getMaxParticipants();
            if (enrolled) {
                metrics.enrolled();
                LOGGER.info("Client {} enrolled in training {}", client.getId(), trainingId);
            } else if (trainingFull) {
                LOGGER.warn("No free places in training {} for client {}",
                        trainingId, client.getId());
            } else {
                LOGGER.warn("Client {} is already enrolled in training {}",
                        client.getId(), trainingId);
            }
            if (!enrolled) {
                metrics.rejected(trainingFull);
            }
            return enrolled;
        } catch (RuntimeException exception) {
            metrics.failed();
            LOGGER.error("Enrollment failed for training {}", trainingId, exception);
            throw exception;
        }
    }

    public int getParticipantsCount(int trainingId) {
        Training training = trainingRepository.findById(trainingId);
        if (training == null) {
            throw new IllegalArgumentException("Тренировка не найдена");
        }
        return training.getParticipantsCount();
    }
}
