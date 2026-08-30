package com.sorting.collection;

import java.lang.reflect.Array;
import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Collector;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * Кастомная реализация динамического массива (CustomArrayList).
 * Поддерживает итерирование, стримы через кастомный Spliterator и сборку через Collector.
 *
 * @param <T> тип хранимых элементов
 */
public class CustomArrayList<T> implements CustomList<T> {

    private static final int DEFAULT_CAPACITY = 10;
    private static final Object[] EMPTY_ELEMENTDATA = {};

    private Object[] elementData;
    private int size;

    public CustomArrayList() {
        this.elementData = new Object[DEFAULT_CAPACITY];
        this.size = 0;
    }

    public CustomArrayList(int initialCapacity) {
        if (initialCapacity < 0) {
            throw new IllegalArgumentException("Некорректная начальная емкость: " + initialCapacity);
        }
        this.elementData = initialCapacity == 0 ? EMPTY_ELEMENTDATA : new Object[initialCapacity];
        this.size = 0;
    }

    public CustomArrayList(Collection<? extends T> collection) {
        if (collection == null) {
            throw new IllegalArgumentException("Исходная коллекция не может быть null");
        }
        this.elementData = collection.toArray();
        this.size = elementData.length;
    }

    @Override
    public void add(T item) {
        ensureCapacity(size + 1);
        elementData[size++] = item;
    }

    @Override
    public void add(int index, T item) {
        checkIndexForAdd(index);
        ensureCapacity(size + 1);
        int numMoved = size - index;
        if (numMoved > 0) {
            System.arraycopy(elementData, index, elementData, index + 1, numMoved);
        }
        elementData[index] = item;
        size++;
    }

    @SuppressWarnings("unchecked")
    @Override
    public T get(int index) {
        checkIndex(index);
        return (T) elementData[index];
    }

    @SuppressWarnings("unchecked")
    @Override
    public T set(int index, T item) {
        checkIndex(index);
        T oldValue = (T) elementData[index];
        elementData[index] = item;
        return oldValue;
    }

    @SuppressWarnings("unchecked")
    @Override
    public T remove(int index) {
        checkIndex(index);
        T oldValue = (T) elementData[index];
        int numMoved = size - index - 1;
        if (numMoved > 0) {
            System.arraycopy(elementData, index + 1, elementData, index, numMoved);
        }
        elementData[--size] = null;
        return oldValue;
    }

    @Override
    public boolean remove(T item) {
        int index = indexOf(item);
        if (index >= 0) {
            remove(index);
            return true;
        }
        return false;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public void clear() {
        for (int i = 0; i < size; i++) {
            elementData[i] = null;
        }
        size = 0;
    }

    @Override
    public boolean contains(T item) {
        return indexOf(item) >= 0;
    }

    @Override
    public int indexOf(T item) {
        if (item == null) {
            for (int i = 0; i < size; i++) {
                if (elementData[i] == null) {
                    return i;
                }
            }
        } else {
            for (int i = 0; i < size; i++) {
                if (item.equals(elementData[i])) {
                    return i;
                }
            }
        }
        return -1;
    }

    @Override
    public void swap(int i, int j) {
        checkIndex(i);
        checkIndex(j);
        if (i == j) return;
        Object temp = elementData[i];
        elementData[i] = elementData[j];
        elementData[j] = temp;
    }

    @Override
    public CustomList<T> copy() {
        CustomArrayList<T> copy = new CustomArrayList<>(this.size);
        for (int i = 0; i < this.size; i++) {
            copy.add(this.get(i));
        }
        return copy;
    }

    @Override
    public Object[] toArray() {
        return Arrays.copyOf(elementData, size);
    }

    @SuppressWarnings("unchecked")
    @Override
    public <E> E[] toArray(E[] a) {
        if (a.length < size) {
            return (E[]) Arrays.copyOf(elementData, size, a.getClass());
        }
        System.arraycopy(elementData, 0, a, 0, size);
        if (a.length > size) {
            a[size] = null;
        }
        return a;
    }

    @Override
    public Iterator<T> iterator() {
        return new CustomIterator();
    }

    @Override
    public Spliterator<T> spliterator() {
        return new CustomArrayListSpliterator(0, size);
    }

    @Override
    public Stream<T> stream() {
        return StreamSupport.stream(spliterator(), false);
    }

    /**
     * Фабричный метод для создания Collector, собирающего элементы Stream в CustomArrayList.
     */
    public static <E> Collector<E, ?, CustomArrayList<E>> collector() {
        return Collector.of(
                CustomArrayList::new,
                CustomArrayList::add,
                (left, right) -> {
                    for (E item : right) {
                        left.add(item);
                    }
                    return left;
                }
        );
    }

    private void ensureCapacity(int minCapacity) {
        if (elementData == EMPTY_ELEMENTDATA) {
            minCapacity = Math.max(DEFAULT_CAPACITY, minCapacity);
        }
        if (minCapacity > elementData.length) {
            int oldCapacity = elementData.length;
            int newCapacity = oldCapacity + (oldCapacity >> 1); // 1.5x
            if (newCapacity < minCapacity) {
                newCapacity = minCapacity;
            }
            elementData = Arrays.copyOf(elementData, newCapacity);
        }
    }

    private void checkIndex(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException(String.format("Индекс %d вне диапазона [0, %d)", index, size));
        }
    }

    private void checkIndexForAdd(int index) {
        if (index < 0 || index > size) {
            throw new IndexOutOfBoundsException(String.format("Индекс вставки %d вне диапазона [0, %d]", index, size));
        }
    }

    @Override
    public String toString() {
        if (size == 0) return "[]";
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < size; i++) {
            sb.append(elementData[i]);
            if (i < size - 1) {
                sb.append(",\n ");
            }
        }
        sb.append("]");
        return sb.toString();
    }

    private class CustomIterator implements Iterator<T> {
        private int cursor = 0;
        private int lastRet = -1;

        @Override
        public boolean hasNext() {
            return cursor < size;
        }

        @SuppressWarnings("unchecked")
        @Override
        public T next() {
            if (cursor >= size) {
                throw new NoSuchElementException();
            }
            lastRet = cursor;
            cursor++;
            return (T) elementData[lastRet];
        }

        @Override
        public void remove() {
            if (lastRet < 0) {
                throw new IllegalStateException();
            }
            CustomArrayList.this.remove(lastRet);
            cursor = lastRet;
            lastRet = -1;
        }
    }

    private class CustomArrayListSpliterator implements Spliterator<T> {
        private int currentOrigin;
        private final int fence;

        CustomArrayListSpliterator(int origin, int fence) {
            this.currentOrigin = origin;
            this.fence = fence;
        }

        @Override
        public boolean tryAdvance(Consumer<? super T> action) {
            if (action == null) throw new NullPointerException();
            if (currentOrigin < fence) {
                @SuppressWarnings("unchecked")
                T item = (T) elementData[currentOrigin++];
                action.accept(item);
                return true;
            }
            return false;
        }

        @Override
        public Spliterator<T> trySplit() {
            int hi = fence;
            int lo = currentOrigin;
            int mid = (lo + hi) >>> 1;
            if (lo >= mid) {
                return null;
            }
            currentOrigin = mid;
            return new CustomArrayListSpliterator(lo, mid);
        }

        @Override
        public long estimateSize() {
            return (long) (fence - currentOrigin);
        }

        @Override
        public int characteristics() {
            return Spliterator.ORDERED | Spliterator.SIZED | Spliterator.SUBSIZED;
        }
    }
}
