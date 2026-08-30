package com.sorting.strategy;

import com.sorting.collection.CustomList;

import java.util.Comparator;

/**
 * Интерфейс паттерна Стратегия (Strategy) для алгоритмов сортировки.
 *
 * @param <T> тип элементов в списке
 */
public interface SortStrategy<T> {

    /**
     * Возвращает понятное человеку название алгоритма сортировки.
     */
    String getName();

    /**
     * Сортирует кастомный список элементов с использованием переданного компаратора.
     * Реализация алгоритма полностью написана с нуля без использования библиотечных сортировок.
     *
     * @param list       список для сортировки
     * @param comparator компаратор для сравнения элементов
     */
    void sort(CustomList<T> list, Comparator<? super T> comparator);

    /**
     * Сортирует список в естественном порядке элементов (Comparable).
     *
     * @param list список для сортировки
     */
    @SuppressWarnings("unchecked")
    default void sort(CustomList<T> list) {
        sort(list, (a, b) -> ((Comparable<Object>) a).compareTo(b));
    }
}
