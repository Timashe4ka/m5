package com.sorting;

import com.sorting.collection.CustomArrayList;
import com.sorting.collection.CustomList;
import com.sorting.model.Bus;
import com.sorting.strategy.EvenOddSortStrategy;
import com.sorting.strategy.QuickSortStrategy;

import java.util.Comparator;

/**
 * Тест для Дополнительного задания 1:
 * Сортировка только четных элементов по числовому полю с сохранением позиций нечетных.
 */
public class EvenOddSortTest {

    public static void run() {
        testEvenOnlySortOnIntegers();
        testEvenOnlySortOnBuses();
    }

    private static void testEvenOnlySortOnIntegers() {
        CustomList<Integer> list = new CustomArrayList<>();
        // Исходные данные: [9, 8, 7, 2, 5, 6, 3, 4, 1]
        // Четные: 8 (поз 1), 2 (поз 3), 6 (поз 5), 4 (поз 7)
        // Нечетные (должны остаться на местах): 9 (0), 7 (2), 5 (4), 3 (6), 1 (8)
        // После сортировки четных: 2, 4, 6, 8
        // Ожидаемый результат: [9, 2, 7, 4, 5, 6, 3, 8, 1]
        int[] src = {9, 8, 7, 2, 5, 6, 3, 4, 1};
        for (int v : src) {
            list.add(v);
        }

        EvenOddSortStrategy<Integer> strategy = new EvenOddSortStrategy<>(new QuickSortStrategy<>(), n -> n);
        strategy.sort(list, Integer::compareTo);

        int[] expected = {9, 2, 7, 4, 5, 6, 3, 8, 1};
        for (int i = 0; i < expected.length; i++) {
            Assert.assertEquals(expected[i], list.get(i), "Элемент на позиции " + i);
        }
    }

    private static void testEvenOnlySortOnBuses() {
        CustomList<Bus> list = new CustomArrayList<>();
        // Пробеги: 101 (нечет), 500 (чет), 303 (нечет), 200 (чет), 400 (чет)
        // Четные пробеги: 500 (поз 1), 200 (поз 3), 400 (поз 4) -> должны стать 200, 400, 500
        // Нечетные пробеги: 101 (поз 0), 303 (поз 2) -> остаются на местах
        list.add(Bus.builder().number("B001").model("M1").mileage(101).build());
        list.add(Bus.builder().number("B002").model("M2").mileage(500).build());
        list.add(Bus.builder().number("B003").model("M3").mileage(303).build());
        list.add(Bus.builder().number("B004").model("M4").mileage(200).build());
        list.add(Bus.builder().number("B005").model("M5").mileage(400).build());

        EvenOddSortStrategy<Bus> strategy = new EvenOddSortStrategy<>(new QuickSortStrategy<>(), Bus::getMileage);
        strategy.sort(list, Comparator.comparingInt(Bus::getMileage));

        Assert.assertEquals(101, list.get(0).getMileage(), "Поз 0 (нечетный)");
        Assert.assertEquals(200, list.get(1).getMileage(), "Поз 1 (четный мин)");
        Assert.assertEquals(303, list.get(2).getMileage(), "Поз 2 (нечетный)");
        Assert.assertEquals(400, list.get(3).getMileage(), "Поз 3 (четный средний)");
        Assert.assertEquals(500, list.get(4).getMileage(), "Поз 4 (четный макс)");
    }
}
