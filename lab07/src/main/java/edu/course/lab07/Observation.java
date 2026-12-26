package edu.course.lab07;

import java.util.Objects;

/**
 * Минимальная предметная модель для профиля «Инженерия систем искусственного интеллекта».
 * Одно наблюдение поступает из источника, имеет метку и число признаков.
 */
public record Observation(
        String source,
        String label,
        int featureCount,
        ObservationStatus status) {

    public Observation {
        Objects.requireNonNull(source, "source");
        Objects.requireNonNull(label, "label");
        Objects.requireNonNull(status, "status");

        if (source.isBlank()) {
            throw new IllegalArgumentException("source must not be blank");
        }
        if (label.isBlank()) {
            throw new IllegalArgumentException("label must not be blank");
        }
        if (featureCount < 0) {
            throw new IllegalArgumentException("featureCount must be non-negative");
        }
    }
}
