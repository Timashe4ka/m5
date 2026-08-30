package com.sorting;

import java.util.Objects;

/**
 * Кастомный легковесный фреймворк проверок (Assert) без использования внешних библиотек.
 */
public final class Assert {

    private Assert() {}

    @FunctionalInterface
    public interface Executable {
        void execute() throws Throwable;
    }

    public static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("Ожидалось true, но получено false. " + message);
        }
    }

    public static void assertFalse(boolean condition, String message) {
        if (condition) {
            throw new AssertionError("Ожидалось false, но получено true. " + message);
        }
    }

    public static void assertEquals(Object expected, Object actual, String message) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(String.format("Ожидалось: <%s>, но получено: <%s>. %s", expected, actual, message));
        }
    }

    public static void assertEquals(double expected, double actual, double delta, String message) {
        if (Math.abs(expected - actual) > delta) {
            throw new AssertionError(String.format("Ожидалось: <%.5f>, но получено: <%.5f> (погрешность %.5f). %s", expected, actual, delta, message));
        }
    }

    public static void assertNotNull(Object obj, String message) {
        if (obj == null) {
            throw new AssertionError("Объект не должен быть null. " + message);
        }
    }

    public static <T extends Throwable> void assertThrows(Class<T> expectedType, Executable executable, String message) {
        try {
            executable.execute();
        } catch (Throwable actualThrown) {
            if (expectedType.isInstance(actualThrown)) {
                return; // Успешно
            }
            throw new AssertionError(String.format("Ожидалось исключение %s, но выброшено %s: %s. %s",
                    expectedType.getName(), actualThrown.getClass().getName(), actualThrown.getMessage(), message));
        }
        throw new AssertionError(String.format("Ожидалось исключение %s, но ничего не было выброшено. %s", expectedType.getName(), message));
    }
}
