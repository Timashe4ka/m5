package com.sorting.ui;

import com.sorting.model.*;
import com.sorting.validation.ValidationException;

import java.util.Scanner;

/**
 * Утилитный класс для безопасного интерактивного чтения данных с консоли
 * с повторным запросом при некорректном вводе и валидацией доменных моделей.
 */
public class InputReader {

    private final Scanner scanner;

    public InputReader(Scanner scanner) {
        this.scanner = scanner;
    }

    public String readString(String prompt, boolean allowBlank) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine();
            if (line == null) {
                line = "";
            }
            line = line.trim();
            if (!allowBlank && line.isEmpty()) {
                System.out.println("Ошибка: Ввод не может быть пустым. Повторите попытку.");
                continue;
            }
            return line;
        }
    }

    public int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine();
            if (line == null) continue;
            line = line.trim();
            try {
                int value = Integer.parseInt(line);
                if (value < min || value > max) {
                    System.out.printf("Ошибка: Число должно быть в диапазоне от %d до %d. Повторите попытку.\n", min, max);
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: Введено не целое число. Повторите попытку.");
            }
        }
    }

    public double readDouble(String prompt, double min, double max) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine();
            if (line == null) continue;
            line = line.trim().replace(',', '.');
            try {
                double value = Double.parseDouble(line);
                if (value < min || value > max) {
                    System.out.printf("Ошибка: Число должно быть в диапазоне от %.2f до %.2f. Повторите попытку.\n", min, max);
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: Введено не вещественное число. Повторите попытку.");
            }
        }
    }

    public Bus readBus() {
        while (true) {
            try {
                System.out.println("--- Ввод данных Автобуса ---");
                String number = readString("Введите гос. номер (например, А123ВС77): ", false);
                String model = readString("Введите модель (например, Mercedes-Benz Citaro): ", false);
                int mileage = readInt("Введите пробег в км (>= 0): ", 0, 5_000_000);
                return Bus.builder().number(number).model(model).mileage(mileage).build();
            } catch (ValidationException e) {
                System.out.println("Ошибка валидации: " + e.getMessage());
                System.out.println("Пожалуйста, введите данные заново.");
            }
        }
    }

    public Car readCar() {
        while (true) {
            try {
                System.out.println("--- Ввод данных Автомобиля ---");
                int power = readInt("Введите мощность в л.с. (> 0): ", 1, 3000);
                String model = readString("Введите модель (например, BMW M5): ", false);
                int year = readInt("Введите год производства (1886..2026): ", 1886, 2026);
                return Car.builder().power(power).model(model).year(year).build();
            } catch (ValidationException e) {
                System.out.println("Ошибка валидации: " + e.getMessage());
                System.out.println("Пожалуйста, введите данные заново.");
            }
        }
    }

    public Student readStudent() {
        while (true) {
            try {
                System.out.println("--- Ввод данных Студента ---");
                String group = readString("Введите номер группы (например, ИТ-401): ", false);
                double gpa = readDouble("Введите средний балл (0.0 .. 5.0): ", 0.0, 5.0);
                int recordBook = readInt("Введите номер зачетной книжки (> 0): ", 1, 999_999_999);
                return Student.builder().groupNumber(group).gpa(gpa).recordBookNumber(recordBook).build();
            } catch (ValidationException e) {
                System.out.println("Ошибка валидации: " + e.getMessage());
                System.out.println("Пожалуйста, введите данные заново.");
            }
        }
    }

    public User readUser() {
        while (true) {
            try {
                System.out.println("--- Ввод данных Пользователя ---");
                String name = readString("Введите имя пользователя: ", false);
                String password = readString("Введите пароль (мин. 4 символа): ", false);
                String email = readString("Введите email: ", false);
                return User.builder().name(name).password(password).email(email).build();
            } catch (ValidationException e) {
                System.out.println("Ошибка валидации: " + e.getMessage());
                System.out.println("Пожалуйста, введите данные заново.");
            }
        }
    }

    public Barrel readBarrel() {
        while (true) {
            try {
                System.out.println("--- Ввод данных Бочки ---");
                double volume = readDouble("Введите объем в литрах (> 0): ", 0.01, 1_000_000.0);
                String storedMaterial = readString("Введите хранимый материал (например, Нефть): ", false);
                String material = readString("Введите материал бочки (например, Сталь): ", false);
                return Barrel.builder().volume(volume).storedMaterial(storedMaterial).material(material).build();
            } catch (ValidationException e) {
                System.out.println("Ошибка валидации: " + e.getMessage());
                System.out.println("Пожалуйста, введите данные заново.");
            }
        }
    }
}
