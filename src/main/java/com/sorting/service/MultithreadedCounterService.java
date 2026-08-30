package com.sorting.service;

import com.sorting.collection.CustomList;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Реализация Дополнительного задания 4:
 * Многопоточный метод для подсчета количества вхождений элемента N в коллекцию
 * с выводом подробного отчета в консоль.
 */
public class MultithreadedCounterService {

    public static class CountResult {
        private final long totalOccurrences;
        private final long elapsedNanos;
        private final int threadCount;
        private final long[] threadCounts;

        public CountResult(long totalOccurrences, long elapsedNanos, int threadCount, long[] threadCounts) {
            this.totalOccurrences = totalOccurrences;
            this.elapsedNanos = elapsedNanos;
            this.threadCount = threadCount;
            this.threadCounts = threadCounts;
        }

        public long getTotalOccurrences() {
            return totalOccurrences;
        }

        public long getElapsedNanos() {
            return elapsedNanos;
        }

        public double getElapsedMillis() {
            return elapsedNanos / 1_000_000.0;
        }

        public int getThreadCount() {
            return threadCount;
        }

        public long[] getThreadCounts() {
            return threadCounts;
        }

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder();
            sb.append("====================================================\n");
            sb.append(String.format(" РЕЗУЛЬТАТ МНОГОПОТОЧНОГО ПОДСЧЕТА ВХОЖДЕНИЙ\n"));
            sb.append("====================================================\n");
            sb.append(String.format(" Количество задействованных потоков: %d\n", threadCount));
            sb.append(String.format(" Всего найдено вхождений:            %d\n", totalOccurrences));
            sb.append(String.format(" Время выполнения:                   %.3f мс (%d нс)\n", getElapsedMillis(), elapsedNanos));
            sb.append("----------------------------------------------------\n");
            sb.append(" Статистика по потокам:\n");
            for (int i = 0; i < threadCounts.length; i++) {
                sb.append(String.format("   Поток #%d: найдено %d совпадений\n", i + 1, threadCounts[i]));
            }
            sb.append("====================================================");
            return sb.toString();
        }
    }

    /**
     * Выполняет подсчет вхождений элемента target в коллекцию с использованием нескольких потоков.
     *
     * @param list       исходная коллекция
     * @param target     искомый элемент
     * @param threadCount количество потоков (если <= 0, берется количество доступных процессоров)
     * @param <T>        тип элементов
     * @return отчет CountResult
     */
    public <T> CountResult countOccurrences(CustomList<T> list, T target, int threadCount) {
        if (list == null) {
            throw new IllegalArgumentException("Коллекция не может быть null");
        }
        if (threadCount <= 0) {
            threadCount = Runtime.getRuntime().availableProcessors();
        }

        int size = list.size();
        if (size == 0) {
            CountResult result = new CountResult(0, 0, threadCount, new long[threadCount]);
            System.out.println(result);
            return result;
        }

        int actualThreads = Math.min(threadCount, size);
        long[] perThreadCount = new long[actualThreads];
        Thread[] threads = new Thread[actualThreads];
        AtomicLong totalCounter = new AtomicLong(0);

        int chunkSize = size / actualThreads;
        int remainder = size % actualThreads;

        long startTime = System.nanoTime();

        int currentStart = 0;
        for (int i = 0; i < actualThreads; i++) {
            final int threadIndex = i;
            final int start = currentStart;
            final int length = chunkSize + (i < remainder ? 1 : 0);
            final int end = start + length;
            currentStart = end;

            threads[i] = new Thread(() -> {
                long localCount = 0;
                for (int idx = start; idx < end; idx++) {
                    T current = list.get(idx);
                    if (target == null) {
                        if (current == null) {
                            localCount++;
                        }
                    } else if (target.equals(current)) {
                        localCount++;
                    }
                }
                perThreadCount[threadIndex] = localCount;
                totalCounter.addAndGet(localCount);
            }, "OccurrencesWorker-" + (i + 1));

            threads[i].start();
        }

        // Ожидание завершения всех рабочих потоков
        for (int i = 0; i < actualThreads; i++) {
            try {
                threads[i].join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.err.println("Поток был прерван во время подсчета: " + e.getMessage());
            }
        }

        long elapsedNanos = System.nanoTime() - startTime;

        CountResult result = new CountResult(totalCounter.get(), elapsedNanos, actualThreads, perThreadCount);
        System.out.println(result);
        return result;
    }

    /**
     * Подсчет с автоматическим выбором количества потоков.
     */
    public <T> CountResult countOccurrences(CustomList<T> list, T target) {
        return countOccurrences(list, target, Runtime.getRuntime().availableProcessors());
    }
}
