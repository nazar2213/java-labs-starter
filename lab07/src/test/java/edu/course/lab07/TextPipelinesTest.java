package edu.course.lab07;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TextPipelinesTest {

    @Test
    void normalizesFiltersAndSortsWithoutChangingInput() {
        List<String> input = new ArrayList<>(List.of("java", "", "git", "maven", "api"));
        List<String> original = new ArrayList<>(input);

        List<String> result = TextPipelines.normalizeAndSort(input);

        assertEquals(List.of("API", "GIT", "JAVA", "MAVEN"), result);
        assertEquals(original, input);
        assertNotSame(input, result);
    }

    @Test
    void returnsEmptyListForEmptyInput() {
        assertEquals(List.of(), TextPipelines.normalizeAndSort(List.of()));
    }

    @Test
    void trimsWhitespaceAndIgnoresNullElements() {
        assertEquals(List.of("A", "JAVA"),
                TextPipelines.normalizeAndSort(java.util.Arrays.asList("  java ", null, " ", "a")));
    }

    @Test
    void rejectsNullList() {
        assertThrows(NullPointerException.class, () -> TextPipelines.normalizeAndSort(null));
    }
}
