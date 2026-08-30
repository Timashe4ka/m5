package com.sorting;

import java.util.ArrayList;
import java.util.List;

/**
 * Автономный исполнитель тестов (Test Runner) без необходимости внешних библиотек.
 */
public class TestRunner {

    private static class TestResult {
        final String name;
        final boolean passed;
        final long elapsedMs;
        final String errorMessage;

        TestResult(String name, boolean passed, long elapsedMs, String errorMessage) {
            this.name = name;
            this.passed = passed;
            this.elapsedMs = elapsedMs;
            this.errorMessage = errorMessage;
        }
    }

    public static void main(String[] args) {
        runAllTests();
    }

    public static boolean runAllTests() {
        System.out.println("================================================================");
        System.out.println("          ЗАПУСК СИСТЕМЫ АВТОМАТИЧЕСКОГО ТЕСТИРОВАНИЯ           ");
        System.out.println("================================================================");

        List<TestResult> results = new ArrayList<>();

        executeTest("Model & Builder Validation Tests", ModelBuilderTest::run, results);
        executeTest("CustomArrayList & Stream API Tests", CustomArrayListTest::run, results);
        executeTest("Sorting Strategy (Quick/Merge/Heap) Tests", SortStrategyTest::run, results);
        executeTest("Even-Odd Selective Sorting [Доп. 1] Tests", EvenOddSortTest::run, results);
        executeTest("Multithreaded Occurrence Counter [Доп. 4] Tests", MultithreadedCounterTest::run, results);
        executeTest("File Storage & Append Mode [Доп. 2] Tests", FileStorageTest::run, results);

        System.out.println("\n----------------------------------------------------------------");
        System.out.println("                        ИТОГОВЫЙ ОТЧЕТ                          ");
        System.out.println("----------------------------------------------------------------");

        int passedCount = 0;
        for (TestResult res : results) {
            String status = res.passed ? "[OK] ПРОЙДЕН" : "[FAIL] ОШИБКА";
            System.out.printf(" %-50s %s (%d мс)\n", res.name, status, res.elapsedMs);
            if (!res.passed) {
                System.out.printf("   --> Причина: %s\n", res.errorMessage);
            } else {
                passedCount++;
            }
        }

        System.out.println("================================================================");
        System.out.printf(" ВСЕГО ТЕСТ-СЬЮТОВ: %d | ПРОЙДЕНО: %d | ОШИБОК: %d\n",
                results.size(), passedCount, results.size() - passedCount);
        System.out.println("================================================================\n");

        return passedCount == results.size();
    }

    private static void executeTest(String testName, Runnable testRunnable, List<TestResult> results) {
        System.out.printf("Запуск: %-50s ... ", testName);
        long start = System.currentTimeMillis();
        try {
            testRunnable.run();
            long elapsed = System.currentTimeMillis() - start;
            System.out.println("OK (" + elapsed + " мс)");
            results.add(new TestResult(testName, true, elapsed, null));
        } catch (Throwable t) {
            long elapsed = System.currentTimeMillis() - start;
            System.out.println("FAIL!");
            results.add(new TestResult(testName, false, elapsed, t.getMessage() != null ? t.getMessage() : t.toString()));
        }
    }
}
