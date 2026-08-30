package com.sorting.collection;

import java.util.stream.Stream;

/**
 * Пользовательский интерфейс динамического списка.
 *
 * @param <T> тип элементов в списке
 */
public interface CustomList<T> extends Iterable<T> {

    /**
     * Добавляет элемент в конец списка.
     */
    void add(T item);

    /**
     * Вставляет элемент по указанному индексу.
     */
    void add(int index, T item);

    /**
     * Возвращает элемент по индексу.
     */
    T get(int index);

    /**
     * Заменяет элемент по индексу.
     */
    T set(int index, T item);

    /**
     * Удаляет элемент по указанному индексу.
     */
    T remove(int index);

    /**
     * Удаляет первое вхождение указанного элемента.
     */
    boolean remove(T item);

    /**
     * Возвращает количество элементов в списке.
     */
    int size();

    /**
     * Проверяет, пуст ли список.
     */
    boolean isEmpty();

    /**
     * Очищает список.
     */
    void clear();

    /**
     * Проверяет наличие элемента в списке.
     */
    boolean contains(T item);

    /**
     * Возвращает индекс первого вхождения элемента или -1.
     */
    int indexOf(T item);

    /**
     * Меняет местами два элемента по их индексам.
     */
    void swap(int i, int j);

    /**
     * Создает поверхностную копию списка.
     */
    CustomList<T> copy();

    /**
     * Возвращает массив элементов.
     */
    Object[] toArray();

    /**
     * Возвращает типизированный массив элементов.
     */
    <E> E[] toArray(E[] a);

    /**
     * Преобразует коллекцию в Java Stream.
     */
    Stream<T> stream();
}
