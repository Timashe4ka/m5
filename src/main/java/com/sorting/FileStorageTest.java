package com.sorting;

import com.sorting.collection.CustomArrayList;
import com.sorting.collection.CustomList;
import com.sorting.model.Bus;
import com.sorting.service.DataPopulationService;
import com.sorting.service.FileStorageService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Тесты для Дополнительного задания 2:
 * Файловое хранилище, чтение/запись через стримы и режим добавления (APPEND).
 */
public class FileStorageTest {

    public static void run() {
        testAppendAndRead();
    }

    private static void testAppendAndRead() {
        FileStorageService storageService = new FileStorageService();
        DataPopulationService populationService = new DataPopulationService();

        try {
            Path tempFile = Files.createTempFile("test_export_", ".txt");
            tempFile.toFile().deleteOnExit();

            CustomList<Bus> batch1 = new CustomArrayList<>();
            batch1.add(Bus.builder().number("A111AA77").model("MAN").mileage(10000).build());
            batch1.add(Bus.builder().number("B222BB77").model("Volvo").mileage(20000).build());

            // 1. Первая запись
            storageService.appendCollection(tempFile, batch1, "Батч 1");
            long sizeAfterFirst = Files.size(tempFile);
            Assert.assertTrue(sizeAfterFirst > 0, "Файл должен быть не пустым после первой записи");

            // 2. Вторая дозапись (Append mode)
            CustomList<Bus> batch2 = new CustomArrayList<>();
            batch2.add(Bus.builder().number("C333CC77").model("Scania").mileage(30000).build());
            storageService.appendCollection(tempFile, batch2, "Батч 2");

            long sizeAfterSecond = Files.size(tempFile);
            Assert.assertTrue(sizeAfterSecond > sizeAfterFirst, "Размер файла после дозаписи должен увеличиться");

            // 3. Проверка чтения через Stream API из тестового файла
            Path sampleBuses = Path.of("data/sample_buses.txt");
            if (Files.exists(sampleBuses)) {
                CustomArrayList<Bus> loaded = populationService.loadFromFile(sampleBuses, DataPopulationService::parseBus);
                Assert.assertTrue(loaded.size() >= 10, "Должно загрузиться минимум 10 автобусов");
                Assert.assertEquals("Mercedes-Benz Citaro", loaded.get(0).getModel(), "Модель первого автобуса");
            }
        } catch (IOException e) {
            throw new RuntimeException("Ошибка тестирования файлового сервиса", e);
        }
    }
}
