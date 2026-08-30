package com.sorting;

import com.sorting.collection.CustomArrayList;
import com.sorting.collection.CustomList;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Тесты для кастомной коллекции CustomArrayList и ее интеграции со Stream API.
 */
public class CustomArrayListTest {

    public static void run() {
        testAddGetSize();
        testInsertRemove();
        testDynamicCapacityGrowth();
        testStreamsAndCollector();
    }

    private static void testAddGetSize() {
        CustomList<String> list = new CustomArrayList<>();
        Assert.assertTrue(list.isEmpty(), "Новый список должен быть пустым");
        Assert.assertEquals(0, list.size(), "Размер нового списка должен быть 0");

        list.add("One");
        list.add("Two");
        list.add("Three");

        Assert.assertFalse(list.isEmpty(), "Список не должен быть пустым");
        Assert.assertEquals(3, list.size(), "Размер списка должен быть 3");
        Assert.assertEquals("One", list.get(0), "Элемент #0");
        Assert.assertEquals("Two", list.get(1), "Элемент #1");
        Assert.assertEquals("Three", list.get(2), "Элемент #2");
    }

    private static void testInsertRemove() {
        CustomList<Integer> list = new CustomArrayList<>();
        list.add(10);
        list.add(30);
        list.add(1, 20); // Вставка в середину

        Assert.assertEquals(3, list.size(), "Размер после вставки");
        Assert.assertEquals(Integer.valueOf(20), list.get(1), "Вставленный элемент");

        int removed = list.remove(1);
        Assert.assertEquals(20, removed, "Удаленный элемент");
        Assert.assertEquals(2, list.size(), "Размер после удаления");
        Assert.assertEquals(Integer.valueOf(30), list.get(1), "Сдвинутый элемент");
    }

    private static void testDynamicCapacityGrowth() {
        CustomList<Integer> list = new CustomArrayList<>(2);
        for (int i = 0; i < 1000; i++) {
            list.add(i);
        }
        Assert.assertEquals(1000, list.size(), "Список должен успешно вырасти до 1000 элементов");
        for (int i = 0; i < 1000; i++) {
            Assert.assertEquals(i, list.get(i), "Элемент по индексу " + i);
        }
    }

    private static void testStreamsAndCollector() {
        CustomList<Integer> list = new CustomArrayList<>();
        for (int i = 1; i <= 10; i++) {
            list.add(i);
        }

        // Проверка метода .stream()
        List<Integer> evens = list.stream()
                .filter(n -> n % 2 == 0)
                .map(n -> n * 10)
                .collect(Collectors.toList());

        Assert.assertEquals(5, evens.size(), "Количество четных");
        Assert.assertEquals(20, evens.get(0), "Первое четное * 10");
        Assert.assertEquals(100, evens.get(4), "Последнее четное * 10");

        // Проверка CustomArrayList.collector()
        CustomArrayList<String> stringList = list.stream()
                .map(n -> "Item-" + n)
                .collect(CustomArrayList.collector());

        Assert.assertEquals(10, stringList.size(), "Собранный через кастомный коллектор список");
        Assert.assertEquals("Item-1", stringList.get(0), "Первый элемент");
    }
}
