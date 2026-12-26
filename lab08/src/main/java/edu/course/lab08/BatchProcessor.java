package edu.course.lab08;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

/** Выполняет пакет независимых задач последовательно или через переданный executor. */
public final class BatchProcessor<T, R> {

    /** Выполняет входные элементы в текущем потоке, сохраняя ошибки отдельных элементов. */
    public List<TaskResult<R>> processSequentially(
            List<T> inputs,
            TaskFunction<T, R> function) {
        Objects.requireNonNull(inputs, "inputs");
        Objects.requireNonNull(function, "function");

        List<TaskResult<R>> results = new ArrayList<>(inputs.size());
        for (int index = 0; index < inputs.size(); index++) {
            try {
                results.add(TaskResult.success(index, function.apply(inputs.get(index))));
            } catch (Exception error) {
                results.add(TaskResult.failure(index, error));
            }
        }
        return List.copyOf(results);
    }

    /**
     * Отправляет независимые задачи в executor и собирает результаты в порядке входного списка.
     * Executor принадлежит вызывающему коду: этот метод не вызывает shutdown.
     * При прерывании ожидания отменяет отправленные задачи и пробрасывает InterruptedException.
     */
    public List<TaskResult<R>> processConcurrently(
            List<T> inputs,
            TaskFunction<T, R> function,
            ExecutorService executor) throws InterruptedException {
        Objects.requireNonNull(inputs, "inputs");
        Objects.requireNonNull(function, "function");
        Objects.requireNonNull(executor, "executor");

        List<Future<TaskResult<R>>> futures = new ArrayList<>(inputs.size());
        for (int index = 0; index < inputs.size(); index++) {
            final int taskIndex = index;
            final T input = inputs.get(index);
            futures.add(executor.submit(() -> {
                try {
                    return TaskResult.success(taskIndex, function.apply(input));
                } catch (Exception error) {
                    return TaskResult.failure(taskIndex, error);
                }
            }));
        }

        List<TaskResult<R>> results = new ArrayList<>(futures.size());
        try {
            // Future сохраняются в порядке входных элементов, поэтому и результат
            // не зависит от того, в каком порядке задачи фактически завершились.
            for (int index = 0; index < futures.size(); index++) {
                try {
                    results.add(futures.get(index).get());
                } catch (ExecutionException error) {
                    Throwable cause = error.getCause();
                    if (cause instanceof Exception exception) {
                        results.add(TaskResult.failure(index, exception));
                    } else {
                        throw new IllegalStateException("Task ended with an Error", cause);
                    }
                }
            }
        } catch (InterruptedException interrupted) {
            futures.forEach(future -> future.cancel(true));
            throw interrupted;
        }
        return List.copyOf(results);
    }
}
