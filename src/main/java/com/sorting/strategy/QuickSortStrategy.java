package com.sorting.strategy;

import com.sorting.collection.CustomList;

import java.util.Comparator;

/**
 * Реализация алгоритма быстрой сортировки (QuickSort) в рамках паттерна Стратегия.
 * Написана с нуля: использует выбор опорного элемента по медиане трех и разбиение Хоара.
 *
 * @param <T> тип сортируемых элементов
 */
public class QuickSortStrategy<T> implements SortStrategy<T> {

    private static final int INSERTION_SORT_THRESHOLD = 16;

    @Override
    public String getName() {
        return "QuickSort (Быстрая сортировка)";
    }

    @Override
    public void sort(CustomList<T> list, Comparator<? super T> comparator) {
        if (list == null || list.size() <= 1) {
            return;
        }
        quickSort(list, 0, list.size() - 1, comparator);
    }

    private void quickSort(CustomList<T> list, int low, int high, Comparator<? super T> comparator) {
        while (low < high) {
            if (high - low < INSERTION_SORT_THRESHOLD) {
                insertionSort(list, low, high, comparator);
                return;
            }

            int pIndex = partition(list, low, high, comparator);

            // Рекурсивно сортируем меньшую часть для оптимизации глубины стека
            if (pIndex - low < high - pIndex) {
                quickSort(list, low, pIndex, comparator);
                low = pIndex + 1;
            } else {
                quickSort(list, pIndex + 1, high, comparator);
                high = pIndex;
            }
        }
    }

    private int partition(CustomList<T> list, int low, int high, Comparator<? super T> comparator) {
        int mid = low + (high - low) / 2;

        // Выбор медианы из трех: low, mid, high
        if (comparator.compare(list.get(mid), list.get(low)) < 0) {
            list.swap(low, mid);
        }
        if (comparator.compare(list.get(high), list.get(low)) < 0) {
            list.swap(low, high);
        }
        if (comparator.compare(list.get(high), list.get(mid)) < 0) {
            list.swap(mid, high);
        }

        T pivot = list.get(mid);
        int i = low - 1;
        int j = high + 1;

        while (true) {
            do {
                i++;
            } while (comparator.compare(list.get(i), pivot) < 0);

            do {
                j--;
            } while (comparator.compare(list.get(j), pivot) > 0);

            if (i >= j) {
                return j;
            }

            list.swap(i, j);
        }
    }

    private void insertionSort(CustomList<T> list, int low, int high, Comparator<? super T> comparator) {
        for (int i = low + 1; i <= high; i++) {
            T key = list.get(i);
            int j = i - 1;
            while (j >= low && comparator.compare(list.get(j), key) > 0) {
                list.set(j + 1, list.get(j));
                j--;
            }
            list.set(j + 1, key);
        }
    }
}
