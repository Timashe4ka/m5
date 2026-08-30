package com.sorting.strategy;

import com.sorting.collection.CustomArrayList;
import com.sorting.collection.CustomList;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.ToIntFunction;

/**
 * Реализация Дополнительного задания 1:
 * Сортировка объектов по числовому полю, при которой объекты с четными значениями этого поля
 * сортируются в натуральном (или заданном компаратором) порядке, а объекты с нечетными значениями
 * остаются строго на своих исходных позициях.
 *
 * Использует паттерн Декоратор/Стратегия, позволяя применять любой базовый алгоритм (QuickSort, MergeSort, HeapSort).
 *
 * @param <T> тип сортируемых элементов
 */
public class EvenOddSortStrategy<T> implements SortStrategy<T> {

    private final SortStrategy<T> underlyingStrategy;
    private final ToIntFunction<T> numericFieldExtractor;

    public EvenOddSortStrategy(SortStrategy<T> underlyingStrategy, ToIntFunction<T> numericFieldExtractor) {
        if (underlyingStrategy == null) {
            throw new IllegalArgumentException("Базовая стратегия сортировки не может быть null");
        }
        if (numericFieldExtractor == null) {
            throw new IllegalArgumentException("Экстрактор числового поля не может быть null");
        }
        this.underlyingStrategy = underlyingStrategy;
        this.numericFieldExtractor = numericFieldExtractor;
    }

    @Override
    public String getName() {
        return String.format("Even-Only Natural Sort [%s] (Четные сортируются, нечетные на местах)", underlyingStrategy.getName());
    }

    @Override
    public void sort(CustomList<T> list, Comparator<? super T> comparator) {
        if (list == null || list.size() <= 1) {
            return;
        }

        // 1. Собираем индексы элементов с четными значениями числового поля
        List<Integer> evenIndices = new ArrayList<>();
        CustomList<T> evenElements = new CustomArrayList<>();

        for (int i = 0; i < list.size(); i++) {
            T item = list.get(i);
            int val = numericFieldExtractor.applyAsInt(item);
            if (val % 2 == 0) {
                evenIndices.add(i);
                evenElements.add(item);
            }
        }

        // Если четных элементов <= 1, сортировать нечего
        if (evenElements.size() <= 1) {
            return;
        }

        // 2. Сортируем только четные элементы выбранным алгоритмом
        underlyingStrategy.sort(evenElements, comparator);

        // 3. Возвращаем отсортированные четные элементы на их исходные позиции
        for (int i = 0; i < evenIndices.size(); i++) {
            int originalIndex = evenIndices.get(i);
            list.set(originalIndex, evenElements.get(i));
        }
    }
}
