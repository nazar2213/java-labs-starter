package edu.course.lab08;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.concurrent.Callable;
import java.util.concurrent.Future;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BatchProcessorTest {

    private final BatchProcessor<Integer, Integer> processor = new BatchProcessor<>();

    @Test
    void processesSequentiallyAndKeepsSuccessfulResultsWhenOneTaskFails() {
        List<Integer> input = new ArrayList<>(List.of(1, 2, 3));
        List<Integer> original = new ArrayList<>(input);

        List<TaskResult<Integer>> results = processor.processSequentially(input, value -> {
            if (value == 2) {
                throw new IllegalArgumentException("bad value");
            }
            return value * 10;
        });

        assertEquals(3, results.size());
        assertEquals(0, results.get(0).index());
        assertEquals(10, results.get(0).value());
        assertTrue(results.get(0).isSuccess());
        assertEquals(1, results.get(1).index());
        assertFalse(results.get(1).isSuccess());
        assertInstanceOf(IllegalArgumentException.class, results.get(1).error());
        assertEquals(2, results.get(2).index());
        assertEquals(30, results.get(2).value());
        assertEquals(original, input);
    }

    @Test
    void preparatoryPartRunsCallablesAndCollectsFuturesInSubmissionOrder() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<Callable<Integer>> tasks = List.of(
                    () -> 10,
                    () -> 20,
                    () -> 30);
            List<Future<Integer>> futures = new ArrayList<>();

            for (Callable<Integer> task : tasks) {
                futures.add(executor.submit(task));
            }

            List<Integer> results = new ArrayList<>();
            for (Future<Integer> future : futures) {
                results.add(future.get());
            }

            assertEquals(List.of(10, 20, 30), results);
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void returnsEmptyListForEmptyInput() {
        assertEquals(List.of(), processor.processSequentially(List.of(), value -> value));
    }

    @Test
    void processesConcurrentlyButReturnsResultsInInputOrder() throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch secondFinished = new CountDownLatch(1);
        try {
            List<TaskResult<Integer>> results = processor.processConcurrently(
                    List.of(1, 2),
                    value -> {
                        if (value == 1) {
                            secondFinished.await();
                        } else {
                            secondFinished.countDown();
                        }
                        return value * 10;
                    },
                    executor);

            assertEquals(List.of(10, 20), results.stream().map(TaskResult::value).toList());
            assertEquals(List.of(0, 1), results.stream().map(TaskResult::index).toList());
            assertFalse(executor.isShutdown(),
                    "BatchProcessor must not shut down an executor owned by its caller");
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void concurrentFailureDoesNotCancelOtherResults() throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(3);
        try {
            List<TaskResult<Integer>> results = processor.processConcurrently(
                    List.of(1, 2, 3),
                    value -> {
                        if (value == 2) {
                            throw new IllegalStateException("cannot process 2");
                        }
                        return value * 100;
                    },
                    executor);

            assertTrue(results.get(0).isSuccess());
            assertFalse(results.get(1).isSuccess());
            assertInstanceOf(IllegalStateException.class, results.get(1).error());
            assertTrue(results.get(2).isSuccess());
            assertEquals(100, results.get(0).value());
            assertEquals(300, results.get(2).value());
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void handlesEmptyConcurrentInput() throws InterruptedException {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        try {
            assertEquals(List.of(), processor.processConcurrently(List.of(), value -> value, executor));
        } finally {
            executor.shutdownNow();
        }
    }
}
