package com.sorting;

import com.sorting.collection.CustomArrayList;
import com.sorting.collection.CustomList;
import com.sorting.model.Car;
import com.sorting.strategy.HeapSortStrategy;
import com.sorting.strategy.MergeSortStrategy;
import com.sorting.strategy.QuickSortStrategy;
import com.sorting.strategy.SortStrategy;

import java.util.Comparator;
import java.util.Random;

/**
 * Тесты для стратегий сортировки: QuickSort, MergeSort, HeapSort.
 */
public class SortStrategyTest {

    public static void run() {
        SortStrategy<Integer> quick = new QuickSortStrategy<>();
        SortStrategy<Integer> merge = new MergeSortStrategy<>();
        SortStrategy<Integer> heap = new HeapSortStrategy<>();

        testAlgorithm(quick);
        testAlgorithm(merge);
        testAlgorithm(heap);

        testDomainModelSorting();
    }

    private static void testAlgorithm(SortStrategy<Integer> strategy) {
        // 1. Пустой список
        CustomList<Integer> empty = new CustomArrayList<>();
        strategy.sort(empty, Integer::compareTo);
        Assert.assertEquals(0, empty.size(), strategy.getName() + " на пустом списке");

        // 2. Один элемент
        CustomList<Integer> single = new CustomArrayList<>();
        single.add(42);
        strategy.sort(single, Integer::compareTo);
        Assert.assertEquals(1, single.size(), strategy.getName() + " на 1 элементе");
        Assert.assertEquals(Integer.valueOf(42), single.get(0), "Значение 1 элемента");

        // 3. Обратно отсортированный массив
        CustomList<Integer> reversed = new CustomArrayList<>();
        for (int i = 100; i >= 1; i--) {
            reversed.add(i);
        }
        strategy.sort(reversed, Integer::compareTo);
        assertSorted(reversed, strategy.getName() + " на обратном массиве");

        // 4. Случайный массив с дубликатами
        CustomList<Integer> randomList = new CustomArrayList<>();
        Random rand = new Random(12345);
        for (int i = 0; i < 500; i++) {
            randomList.add(rand.nextInt(100));
        }
        strategy.sort(randomList, Integer::compareTo);
        assertSorted(randomList, strategy.getName() + " на случайном массиве");
    }

    private static void testDomainModelSorting() {
        CustomList<Car> cars = new CustomArrayList<>();
        cars.add(Car.builder().power(500).model("BMW M5").year(2021).build());
        cars.add(Car.builder().power(249).model("Toyota Camry").year(2020).build());
        cars.add(Car.builder().power(500).model("Audi RS6").year(2022).build());
        cars.add(Car.builder().power(150).model("Honda Civic").year(2018).build());

        SortStrategy<Car> strategy = new QuickSortStrategy<>();
        strategy.sort(cars); // Natural 3-field sort

        Assert.assertEquals(150, cars.get(0).getPower(), "Самая слабая машина первая");
        Assert.assertEquals(249, cars.get(1).getPower(), "Вторая машина");
        Assert.assertEquals("Audi RS6", cars.get(2).getModel(), "При равной мощности 500 Audi раньше BMW");
        Assert.assertEquals("BMW M5", cars.get(3).getModel(), "BMW M5 последняя");
    }

    private static void assertSorted(CustomList<Integer> list, String context) {
        for (int i = 0; i < list.size() - 1; i++) {
            if (list.get(i) > list.get(i + 1)) {
                throw new AssertionError(String.format("Список не отсортирован (%s): индекс %d (%d) > индекс %d (%d)",
                        context, i, list.get(i), i + 1, list.get(i + 1)));
            }
        }
    }
}
