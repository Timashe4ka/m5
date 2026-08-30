package com.sorting.strategy;

import com.sorting.collection.CustomList;

import java.util.Comparator;

/**
 * Реализация алгоритма пирамидальной сортировки (HeapSort) в рамках паттерна Стратегия.
 * Написана с нуля: сортировка in-place с гарантированной сложностью O(N log N) и O(1) памяти.
 *
 * @param <T> тип сортируемых элементов
 */
public class HeapSortStrategy<T> implements SortStrategy<T> {

    @Override
    public String getName() {
        return "HeapSort (Пирамидальная сортировка)";
    }

    @Override
    public void sort(CustomList<T> list, Comparator<? super T> comparator) {
        if (list == null || list.size() <= 1) {
            return;
        }
        int n = list.size();

        // Построение max-кучи (heapify) снизу вверх
        for (int i = n / 2 - 1; i >= 0; i--) {
            siftDown(list, n, i, comparator);
        }

        // Извлечение элементов из кучи по одному
        for (int i = n - 1; i > 0; i--) {
            list.swap(0, i);
            siftDown(list, i, 0, comparator);
        }
    }

    private void siftDown(CustomList<T> list, int n, int i, Comparator<? super T> comparator) {
        while (true) {
            int largest = i;
            int left = 2 * i + 1;
            int right = 2 * i + 2;

            if (left < n && comparator.compare(list.get(left), list.get(largest)) > 0) {
                largest = left;
            }

            if (right < n && comparator.compare(list.get(right), list.get(largest)) > 0) {
                largest = right;
            }

            if (largest == i) {
                break;
            }

            list.swap(i, largest);
            i = largest;
        }
    }
}
