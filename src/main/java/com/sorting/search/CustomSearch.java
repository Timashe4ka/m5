package com.sorting.search;

import com.sorting.collection.CustomArrayList;
import com.sorting.collection.CustomList;

import java.util.Comparator;
import java.util.function.Predicate;

/**
 * Кастомные реализации алгоритмов поиска, написанные с нуля:
 * 1. Бинарный поиск (Binary Search) для отсортированных коллекций
 * 2. Линейный поиск (Linear Search) по предикату
 */
public final class CustomSearch {

    private CustomSearch() {
        // Утилитный класс
    }

    /**
     * Выполняет бинарный поиск элемента в отсортированном списке с использованием переданного компаратора.
     *
     * @param list       отсортированный список
     * @param key        искомый элемент
     * @param comparator компаратор
     * @param <T>        тип элементов
     * @return индекс найденного элемента или (-insertionPoint - 1)
     */
    public static <T> int binarySearch(CustomList<T> list, T key, Comparator<? super T> comparator) {
        if (list == null || key == null || comparator == null) {
            throw new IllegalArgumentException("Параметры бинарного поиска не могут быть null");
        }
        int low = 0;
        int high = list.size() - 1;

        while (low <= high) {
            int mid = (low + high) >>> 1;
            T midVal = list.get(mid);
            int cmp = comparator.compare(midVal, key);

            if (cmp < 0) {
                low = mid + 1;
            } else if (cmp > 0) {
                high = mid - 1;
            } else {
                return mid; // Элемент найден
            }
        }
        return -(low + 1); // Не найден
    }

    /**
     * Выполняет бинарный поиск элемента в естественном порядке (Comparable).
     */
    @SuppressWarnings("unchecked")
    public static <T extends Comparable<? super T>> int binarySearch(CustomList<T> list, T key) {
        return binarySearch(list, key, (a, b) -> ((Comparable<Object>) a).compareTo(b));
    }

    /**
     * Выполняет линейный поиск первого элемента, удовлетворяющего условию.
     */
    public static <T> int findFirstIndex(CustomList<T> list, Predicate<T> predicate) {
        if (list == null || predicate == null) {
            return -1;
        }
        for (int i = 0; i < list.size(); i++) {
            if (predicate.test(list.get(i))) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Находит все элементы, удовлетворяющие условию.
     */
    public static <T> CustomList<T> findAll(CustomList<T> list, Predicate<T> predicate) {
        CustomList<T> result = new CustomArrayList<>();
        if (list == null || predicate == null) {
            return result;
        }
        for (T item : list) {
            if (predicate.test(item)) {
                result.add(item);
            }
        }
        return result;
    }
}
