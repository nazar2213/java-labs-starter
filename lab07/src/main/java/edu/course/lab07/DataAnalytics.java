package edu.course.lab07;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/** Аналитические операции над наблюдениями с использованием Stream API. */
public final class DataAnalytics {

    private DataAnalytics() {
    }

    /** Возвращает только успешно обработанные наблюдения. */
    public static List<Observation> processedObservations(List<Observation> observations) {
        Objects.requireNonNull(observations, "observations");

        return observations.stream()
                .filter(observation -> observation.status() == ObservationStatus.PROCESSED)
                .toList();
    }

    /** Возвращает нормализованные метки в алфавитном порядке. */
    public static List<String> normalizedLabels(List<Observation> observations) {
        Objects.requireNonNull(observations, "observations");

        return observations.stream()
                .map(Observation::label)
                .map(String::trim)
                .map(value -> value.toLowerCase(Locale.ROOT))
                .distinct()
                .sorted()
                .toList();
    }

    /** Считает число наблюдений из каждого источника. */
    public static Map<String, Long> countBySource(List<Observation> observations) {
        Objects.requireNonNull(observations, "observations");

        return observations.stream()
                .collect(Collectors.groupingBy(
                        Observation::source,
                        Collectors.counting()));
    }

    /** Возвращает наблюдение с наибольшим числом признаков. */
    public static Optional<Observation> mostFeatures(List<Observation> observations) {
        Objects.requireNonNull(observations, "observations");

        return observations.stream()
                .max(Comparator.comparingInt(Observation::featureCount));
    }

    /**
     * Сортирует сначала по имени источника (по возрастанию),
     * затем по числу признаков (по убыванию).
     */
    public static List<Observation> sortBySourceThenFeatureCount(
            List<Observation> observations) {
        Objects.requireNonNull(observations, "observations");

        return observations.stream()
                .sorted(Comparator.comparing(Observation::source)
                        .thenComparing(Observation::featureCount, Comparator.reverseOrder()))
                .toList();
    }
}
