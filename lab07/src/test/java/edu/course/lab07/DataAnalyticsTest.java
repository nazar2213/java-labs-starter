package edu.course.lab07;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DataAnalyticsTest {

    private final Observation first = new Observation("camera", " Cat ", 12,
            ObservationStatus.PROCESSED);
    private final Observation second = new Observation("sensor", "dog", 7,
            ObservationStatus.NEW);
    private final Observation third = new Observation("camera", "cat", 20,
            ObservationStatus.REJECTED);

    @Test
    void filtersProcessedObservationsAndKeepsInputUnchanged() {
        List<Observation> input = new ArrayList<>(List.of(first, second, third));
        List<Observation> original = new ArrayList<>(input);

        assertEquals(List.of(first), DataAnalytics.processedObservations(input));
        assertEquals(original, input);
        assertEquals(List.of(), DataAnalytics.processedObservations(List.of()));
    }

    @Test
    void normalizesDeduplicatesAndSortsLabels() {
        assertEquals(List.of("cat", "dog"),
                DataAnalytics.normalizedLabels(List.of(first, second, third)));
        assertEquals(List.of(), DataAnalytics.normalizedLabels(List.of()));
    }

    @Test
    void countsObservationsBySource() {
        assertEquals(Map.of("camera", 2L, "sensor", 1L),
                DataAnalytics.countBySource(List.of(first, second, third)));
        assertEquals(Map.of(), DataAnalytics.countBySource(List.of()));
    }

    @Test
    void findsMaximumOrReturnsEmptyOptional() {
        assertEquals(Optional.of(third), DataAnalytics.mostFeatures(List.of(first, second, third)));
        assertFalse(DataAnalytics.mostFeatures(List.of()).isPresent());
    }

    @Test
    void sortsBySourceAscendingAndFeatureCountDescending() {
        assertEquals(List.of(third, first, second),
                DataAnalytics.sortBySourceThenFeatureCount(List.of(first, second, third)));
    }

    @Test
    void rejectsNullCollection() {
        assertThrows(NullPointerException.class, () -> DataAnalytics.countBySource(null));
    }

    @Test
    void validatesObservationFields() {
        assertThrows(IllegalArgumentException.class,
                () -> new Observation("camera", "cat", -1, ObservationStatus.NEW));
        assertThrows(IllegalArgumentException.class,
                () -> new Observation(" ", "cat", 1, ObservationStatus.NEW));
    }
}
