package com.sorting;

import com.sorting.collection.CustomArrayList;
import com.sorting.collection.CustomList;
import com.sorting.model.User;
import com.sorting.service.MultithreadedCounterService;

import java.util.Random;

/**
 * Тесты для Дополнительного задания 4:
 * Многопоточный подсчет вхождений элемента N в коллекцию.
 */
public class MultithreadedCounterTest {

    public static void run() {
        testEmptyAndSingleThread();
        testMultiThreadAccuracy();
    }

    private static void testEmptyAndSingleThread() {
        MultithreadedCounterService service = new MultithreadedCounterService();
        CustomList<String> empty = new CustomArrayList<>();
        MultithreadedCounterService.CountResult res = service.countOccurrences(empty, "Target", 4);
        Assert.assertEquals(0L, res.getTotalOccurrences(), "Вхождений в пустом списке 0");
    }

    private static void testMultiThreadAccuracy() {
        MultithreadedCounterService service = new MultithreadedCounterService();
        CustomList<User> users = new CustomArrayList<>();

        User target = User.builder().name("TargetUser").password("pass123").email("target@corp.ru").build();
        User other1 = User.builder().name("Other1").password("pass123").email("other1@corp.ru").build();
        User other2 = User.builder().name("Other2").password("pass123").email("other2@corp.ru").build();

        int expectedOccurrences = 450;
        int totalElements = 5000;

        Random rand = new Random(42);
        int addedTarget = 0;

        for (int i = 0; i < totalElements; i++) {
            if (addedTarget < expectedOccurrences && (rand.nextDouble() < 0.1 || i >= totalElements - (expectedOccurrences - addedTarget))) {
                users.add(target);
                addedTarget++;
            } else {
                users.add(rand.nextBoolean() ? other1 : other2);
            }
        }

        Assert.assertEquals(expectedOccurrences, addedTarget, "Всего внедрено целевых объектов");

        // Тестируем различные конфигурации потоков (1, 2, 4, 8, 16)
        int[] threadConfigs = {1, 2, 4, 8, 16};
        for (int threads : threadConfigs) {
            MultithreadedCounterService.CountResult res = service.countOccurrences(users, target, threads);
            Assert.assertEquals((long) expectedOccurrences, res.getTotalOccurrences(),
                    String.format("Точность подсчета при %d потоках", threads));
        }
    }
}
