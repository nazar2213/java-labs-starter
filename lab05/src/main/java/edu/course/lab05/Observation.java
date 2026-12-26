package edu.course.lab05;

import java.util.Objects;

public record Observation(String id, String label, String source,
                          int featureCount, ObservationStatus status) {
    public Observation {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(label, "label");
        Objects.requireNonNull(source, "source");
        Objects.requireNonNull(status, "status");
        if (id.isBlank() || label.isBlank() || source.isBlank()) {
            throw new IllegalArgumentException("Text fields must not be blank");
        }
        if (featureCount < 0) {
            throw new IllegalArgumentException("featureCount must be non-negative");
        }
    }
}
