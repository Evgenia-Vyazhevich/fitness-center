package repository;

import model.Training;

public interface TrainingRepository {
    long activeBookings(int clientId);
    void save(Training training);
    Training findById(int id);
}
