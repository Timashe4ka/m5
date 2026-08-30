package com.sorting.validation;

/**
 * Исключение, выбрасываемое при ошибке валидации данных доменных моделей.
 */
public class ValidationException extends RuntimeException {
    public ValidationException(String message) {
        super(message);
    }

    public ValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}
