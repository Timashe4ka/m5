package com.sorting.strategy;

import com.sorting.collection.CustomList;

import java.util.Comparator;

/**
 * Реализация алгоритма сортировки слиянием (MergeSort) в рамках паттерна Стратегия.
 * Написана с нуля: гарантирует стабильность сортировки и временную сложность O(N log N).
 *
 * @param <T> тип сортируемых элементов
 */
public class MergeSortStrategy<T> implements SortStrategy<T> {

    @Override
    public String getName() {
        return "MergeSort (Сортировка слиянием)";
    }

    @Override
    public void sort(CustomList<T> list, Comparator<? super T> comparator) {
        if (list == null || list.size() <= 1) {
            return;
        }
        @SuppressWarnings("unchecked")
        T[] aux = (T[]) new Object[list.size()];
        mergeSort(list, aux, 0, list.size() - 1, comparator);
    }

    private void mergeSort(CustomList<T> list, T[] aux, int low, int high, Comparator<? super T> comparator) {
        if (low >= high) {
            return;
        }
        int mid = low + (high - low) / 2;
        mergeSort(list, aux, low, mid, comparator);
        mergeSort(list, aux, mid + 1, high, comparator);

        // Оптимизация: если уже отсортировано, слияние не требуется
        if (comparator.compare(list.get(mid), list.get(mid + 1)) <= 0) {
            return;
        }

        merge(list, aux, low, mid, high, comparator);
    }

    private void merge(CustomList<T> list, T[] aux, int low, int mid, int high, Comparator<? super T> comparator) {
        for (int k = low; k <= high; k++) {
            aux[k] = list.get(k);
        }

        int i = low;
        int j = mid + 1;

        for (int k = low; k <= high; k++) {
            if (i > mid) {
                list.set(k, aux[j++]);
            } else if (j > high) {
                list.set(k, aux[i++]);
            } else if (comparator.compare(aux[j], aux[i]) < 0) {
                list.set(k, aux[j++]);
            } else {
                list.set(k, aux[i++]);
            }
        }
    }
}
