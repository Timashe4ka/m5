package com.sorting.service;

import com.sorting.collection.CustomArrayList;
import com.sorting.model.*;
import com.sorting.validation.ValidationException;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Сервис для заполнения кастомных коллекций различными способами с использованием Java Stream API:
 * 1. Генерация случайных валидных данных (Stream API)
 * 2. Чтение и парсинг из файла с валидацией (Stream API)
 * 3. Ручной ввод
 */
public class DataPopulationService {

    private static final Random RANDOM = new Random();

    // Наборы тестовых данных для реалистичной случайной генерации
    private static final String[] BUS_MODELS = {"Mercedes-Benz Citaro", "MAN Lion's City", "Scania Citywide", "Volvo 7900", "LiAZ-5292", "MAZ-203", "Solaris Urbino"};
    private static final String[] CAR_MODELS = {"Toyota Camry", "BMW M5", "Audi A6", "Mercedes-Benz E-Class", "Porsche 911", "Tesla Model S", "Honda Accord", "Lexus ES"};
    private static final String[] STUDENT_GROUPS = {"ИТ-401", "ПИ-302", "ИВТ-201", "КИС-101", "АСУ-501", "ИБ-202"};
    private static final String[] USER_NAMES = {"Alexander", "Maria", "Ivan", "Olga", "Dmitry", "Elena", "Sergey", "Anna", "Maxim", "Tatiana"};
    private static final String[] EMAIL_DOMAINS = {"gmail.com", "yandex.ru", "mail.ru", "corp.dev", "edu.ru"};
    private static final String[] BARREL_CONTENTS = {"Нефть", "Бензин АИ-95", "Дизельное топливо", "Машинное масло", "Вода", "Спирт", "Химический реагент"};
    private static final String[] BARREL_MATERIALS = {"Сталь", "Алюминий", "Дуб", "Пластик HDPE", "Нержавеющая сталь", "Титан"};

    // --- Генерация случайных данных через Stream API ---

    public CustomArrayList<Bus> generateRandomBuses(int count) {
        if (count < 0) throw new IllegalArgumentException("Количество элементов не может быть отрицательным: " + count);
        return IntStream.range(0, count)
                .mapToObj(i -> {
                    String number = String.format("A%03dBC%02d", RANDOM.nextInt(900) + 100, RANDOM.nextInt(90) + 10);
                    String model = BUS_MODELS[RANDOM.nextInt(BUS_MODELS.length)];
                    int mileage = RANDOM.nextInt(500_000);
                    return Bus.builder().number(number).model(model).mileage(mileage).build();
                })
                .collect(CustomArrayList.collector());
    }

    public CustomArrayList<Car> generateRandomCars(int count) {
        if (count < 0) throw new IllegalArgumentException("Количество элементов не может быть отрицательным: " + count);
        return IntStream.range(0, count)
                .mapToObj(i -> {
                    int power = 100 + RANDOM.nextInt(600); // 100 .. 700 л.с.
                    String model = CAR_MODELS[RANDOM.nextInt(CAR_MODELS.length)];
                    int year = 1995 + RANDOM.nextInt(32); // 1995 .. 2026
                    return Car.builder().power(power).model(model).year(year).build();
                })
                .collect(CustomArrayList.collector());
    }

    public CustomArrayList<Student> generateRandomStudents(int count) {
        if (count < 0) throw new IllegalArgumentException("Количество элементов не может быть отрицательным: " + count);
        return IntStream.range(0, count)
                .mapToObj(i -> {
                    String group = STUDENT_GROUPS[RANDOM.nextInt(STUDENT_GROUPS.length)];
                    double gpa = Math.round((2.5 + RANDOM.nextDouble() * 2.5) * 100.0) / 100.0; // 2.50 .. 5.00
                    int recordBook = 100000 + RANDOM.nextInt(900000);
                    return Student.builder().groupNumber(group).gpa(gpa).recordBookNumber(recordBook).build();
                })
                .collect(CustomArrayList.collector());
    }

    public CustomArrayList<User> generateRandomUsers(int count) {
        if (count < 0) throw new IllegalArgumentException("Количество элементов не может быть отрицательным: " + count);
        return IntStream.range(0, count)
                .mapToObj(i -> {
                    String name = USER_NAMES[RANDOM.nextInt(USER_NAMES.length)] + (i + 1);
                    String email = name.toLowerCase() + "@" + EMAIL_DOMAINS[RANDOM.nextInt(EMAIL_DOMAINS.length)];
                    String password = "Pass" + (1000 + RANDOM.nextInt(9000));
                    return User.builder().name(name).password(password).email(email).build();
                })
                .collect(CustomArrayList.collector());
    }

    public CustomArrayList<Barrel> generateRandomBarrels(int count) {
        if (count < 0) throw new IllegalArgumentException("Количество элементов не может быть отрицательным: " + count);
        return IntStream.range(0, count)
                .mapToObj(i -> {
                    double volume = Math.round((50.0 + RANDOM.nextDouble() * 950.0) * 100.0) / 100.0; // 50.00 .. 1000.00 л
                    String storedMaterial = BARREL_CONTENTS[RANDOM.nextInt(BARREL_CONTENTS.length)];
                    String material = BARREL_MATERIALS[RANDOM.nextInt(BARREL_MATERIALS.length)];
                    return Barrel.builder().volume(volume).storedMaterial(storedMaterial).material(material).build();
                })
                .collect(CustomArrayList.collector());
    }

    // --- Загрузка и парсинг из файла с валидацией через Stream API ---

    public <T> CustomArrayList<T> loadFromFile(Path path, Function<String, T> lineParser) throws IOException {
        if (!Files.exists(path)) {
            throw new IOException("Файл не найден: " + path.toAbsolutePath());
        }
        try (Stream<String> lines = Files.lines(path)) {
            return lines
                    .map(String::trim)
                    .filter(line -> !line.isEmpty() && !line.startsWith("#"))
                    .map(lineParser)
                    .collect(CustomArrayList.collector());
        }
    }

    // --- Функции парсинга строк с валидацией ---

    public static Bus parseBus(String line) {
        String[] parts = line.split("[,;]");
        if (parts.length < 3) {
            throw new ValidationException("Некорректная строка для Bus (ожидается: номер, модель, пробег): " + line);
        }
        try {
            return Bus.builder()
                    .number(parts[0].trim())
                    .model(parts[1].trim())
                    .mileage(Integer.parseInt(parts[2].trim()))
                    .build();
        } catch (NumberFormatException e) {
            throw new ValidationException("Некорректный числовой формат пробега в строке: " + line, e);
        }
    }

    public static Car parseCar(String line) {
        String[] parts = line.split("[,;]");
        if (parts.length < 3) {
            throw new ValidationException("Некорректная строка для Car (ожидается: мощность, модель, год): " + line);
        }
        try {
            return Car.builder()
                    .power(Integer.parseInt(parts[0].trim()))
                    .model(parts[1].trim())
                    .year(Integer.parseInt(parts[2].trim()))
                    .build();
        } catch (NumberFormatException e) {
            throw new ValidationException("Некорректный числовой формат мощности/года в строке: " + line, e);
        }
    }

    public static Student parseStudent(String line) {
        String[] parts = line.split("[,;]");
        if (parts.length < 3) {
            throw new ValidationException("Некорректная строка для Student (ожидается: группа, gpa, номер зачетки): " + line);
        }
        try {
            return Student.builder()
                    .groupNumber(parts[0].trim())
                    .gpa(Double.parseDouble(parts[1].trim().replace(',', '.')))
                    .recordBookNumber(Integer.parseInt(parts[2].trim()))
                    .build();
        } catch (NumberFormatException e) {
            throw new ValidationException("Некорректный числовой формат балла/зачетки в строке: " + line, e);
        }
    }

    public static User parseUser(String line) {
        String[] parts = line.split("[,;]");
        if (parts.length < 3) {
            throw new ValidationException("Некорректная строка для User (ожидается: имя, пароль, email): " + line);
        }
        return User.builder()
                .name(parts[0].trim())
                .password(parts[1].trim())
                .email(parts[2].trim())
                .build();
    }

    public static Barrel parseBarrel(String line) {
        String[] parts = line.split("[,;]");
        if (parts.length < 3) {
            throw new ValidationException("Некорректная строка для Barrel (ожидается: объем, хранимый материал, материал): " + line);
        }
        try {
            return Barrel.builder()
                    .volume(Double.parseDouble(parts[0].trim().replace(',', '.')))
                    .storedMaterial(parts[1].trim())
                    .material(parts[2].trim())
                    .build();
        } catch (NumberFormatException e) {
            throw new ValidationException("Некорректный числовой формат объема в строке: " + line, e);
        }
    }
}
