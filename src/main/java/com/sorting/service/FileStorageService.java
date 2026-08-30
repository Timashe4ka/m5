package com.sorting.service;

import com.sorting.collection.CustomList;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Реализация Дополнительного задания 2:
 * Сервис записи отсортированных коллекций и найденных значений в файл в режиме добавления (APPEND).
 */
public class FileStorageService {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * Дозаписывает отсортированную коллекцию в файл.
     *
     * @param filePath путь к файлу
     * @param list     коллекция элементов
     * @param title    заголовок/описание операции
     * @param <T>      тип элементов
     * @throws IOException при ошибках ввода-вывода
     */
    public <T> void appendCollection(Path filePath, CustomList<T> list, String title) throws IOException {
        if (filePath == null || list == null) {
            throw new IllegalArgumentException("Путь к файлу и коллекция не могут быть null");
        }

        // Создаем родительские директории при необходимости
        if (filePath.getParent() != null) {
            Files.createDirectories(filePath.getParent());
        }

        try (BufferedWriter writer = Files.newBufferedWriter(
                filePath,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.WRITE,
                StandardOpenOption.APPEND)) {

            writer.write(String.format("=== [%s] %s (Размер: %d) ===\n",
                    LocalDateTime.now().format(FORMATTER),
                    title != null ? title : "Экспорт коллекции",
                    list.size()));

            for (int i = 0; i < list.size(); i++) {
                writer.write(String.format("%4d. %s\n", i + 1, list.get(i).toString()));
            }
            writer.write("\n");
        }
    }

    /**
     * Дозаписывает результаты поиска в файл.
     */
    public <T> void appendSearchResults(Path filePath, String searchQuery, CustomList<T> results) throws IOException {
        if (filePath == null || results == null) {
            throw new IllegalArgumentException("Путь к файлу и результаты не могут быть null");
        }

        if (filePath.getParent() != null) {
            Files.createDirectories(filePath.getParent());
        }

        try (BufferedWriter writer = Files.newBufferedWriter(
                filePath,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.WRITE,
                StandardOpenOption.APPEND)) {

            writer.write(String.format("=== [%s] Результаты поиска: '%s' (Найдено: %d) ===\n",
                    LocalDateTime.now().format(FORMATTER),
                    searchQuery != null ? searchQuery : "",
                    results.size()));

            for (int i = 0; i < results.size(); i++) {
                writer.write(String.format("  [%d] %s\n", i + 1, results.get(i).toString()));
            }
            writer.write("\n");
        }
    }

    /**
     * Дозаписывает произвольный отчет (например, многопоточный подсчет) в файл.
     */
    public void appendReport(Path filePath, String report) throws IOException {
        if (filePath == null || report == null) {
            throw new IllegalArgumentException("Путь к файлу и отчет не могут быть null");
        }

        if (filePath.getParent() != null) {
            Files.createDirectories(filePath.getParent());
        }

        try (BufferedWriter writer = Files.newBufferedWriter(
                filePath,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.WRITE,
                StandardOpenOption.APPEND)) {

            writer.write(String.format("[%s]\n%s\n\n", LocalDateTime.now().format(FORMATTER), report));
        }
    }
}
