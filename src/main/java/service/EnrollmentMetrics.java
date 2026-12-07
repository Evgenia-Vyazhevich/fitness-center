package service;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;

final class EnrollmentMetrics {
    private final Counter operations;
    private final Counter success;
    private final Counter errors;
    private final Counter enrolled;
    private final Counter full;
    private final Counter duplicate;
    private final Counter failed;

    EnrollmentMetrics(MeterRegistry registry) {
        operations = registry.counter("application.operations");
        success = registry.counter("application.operations.success");
        errors = registry.counter("application.operations.error");
        enrolled = registry.counter("fitness.training.enrollments", "outcome", "enrolled");
        full = registry.counter("fitness.training.enrollments", "outcome", "full");
        duplicate = registry.counter("fitness.training.enrollments", "outcome", "duplicate");
        failed = registry.counter("fitness.training.enrollments", "outcome", "failed");
    }

    void enrolled() {
        operations.increment();
        success.increment();
        enrolled.increment();
    }

    void rejected(boolean trainingFull) {
        operations.increment();
        errors.increment();
        (trainingFull ? full : duplicate).increment();
    }

    void failed() {
        operations.increment();
        errors.increment();
        failed.increment();
    }
}
