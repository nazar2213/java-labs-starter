package edu.course.lab07;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

/** Подготовительное упражнение на filter, map и sorted. */
public final class TextPipelines {

    private TextPipelines() {
    }

    /**
     * Удаляет пустые строки, переводит остальные в верхний регистр
     * и сортирует по длине, а затем лексикографически.
     * Исходный список не изменяется.
     */
    public static List<String> normalizeAndSort(List<String> values) {
        Objects.requireNonNull(values, "values");

        return values.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .map(value -> value.toUpperCase(Locale.ROOT))
                .sorted((first, second) -> {
                    int lengthComparison = Integer.compare(first.length(), second.length());
                    return lengthComparison != 0
                            ? lengthComparison
                            : first.compareTo(second);
                })
                .toList();
    }
}
