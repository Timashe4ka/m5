package com.sorting.validation;

import java.util.regex.Pattern;

/**
 * Утилитный класс для валидации полей доменных объектов.
 */
public final class Validator {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private Validator() {
        // Утилитный класс
    }

    public static void requireNotBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(String.format("Поле '%s' не должно быть пустым", fieldName));
        }
    }

    public static void requireNonNegative(int value, String fieldName) {
        if (value < 0) {
            throw new ValidationException(String.format("Поле '%s' должно быть неотрицательным (получено: %d)", fieldName, value));
        }
    }

    public static void requirePositive(int value, String fieldName) {
        if (value <= 0) {
            throw new ValidationException(String.format("Поле '%s' должно быть строго больше 0 (получено: %d)", fieldName, value));
        }
    }

    public static void requirePositive(double value, String fieldName) {
        if (value <= 0.0) {
            throw new ValidationException(String.format("Поле '%s' должно быть строго больше 0.0 (получено: %.2f)", fieldName, value));
        }
    }

    public static void requireInRange(int value, int min, int max, String fieldName) {
        if (value < min || value > max) {
            throw new ValidationException(String.format("Поле '%s' должно быть в диапазоне [%d, %d] (получено: %d)", fieldName, min, max, value));
        }
    }

    public static void requireInRange(double value, double min, double max, String fieldName) {
        if (value < min || value > max) {
            throw new ValidationException(String.format("Поле '%s' должно быть в диапазоне [%.2f, %.2f] (получено: %.2f)", fieldName, min, max, value));
        }
    }

    public static void requireValidEmail(String email, String fieldName) {
        requireNotBlank(email, fieldName);
        if (!EMAIL_PATTERN.matcher(email.trim()).matches()) {
            throw new ValidationException(String.format("Поле '%s' имеет некорректный формат email: '%s'", fieldName, email));
        }
    }

    public static void requireMinLength(String value, int minLength, String fieldName) {
        requireNotBlank(value, fieldName);
        if (value.trim().length() < minLength) {
            throw new ValidationException(String.format("Поле '%s' должно содержать минимум %d символов", fieldName, minLength));
        }
    }
}
