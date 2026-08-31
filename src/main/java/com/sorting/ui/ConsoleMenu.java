package com.sorting.ui;

import com.sorting.collection.CustomArrayList;
import com.sorting.collection.CustomList;
import com.sorting.model.*;
import com.sorting.search.CustomSearch;
import com.sorting.service.DataPopulationService;
import com.sorting.service.FileStorageService;
import com.sorting.service.MultithreadedCounterService;
import com.sorting.strategy.*;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.Scanner;
import java.util.function.ToIntFunction;

/**
 * Главный консольный интерфейс управления приложением.
 * Выполняется в бесконечном цикле до явного выбора пользователем пункта 'Выход'.
 */
public class ConsoleMenu {

    private final Scanner scanner;
    private final InputReader reader;
    private final DataPopulationService populationService;
    private final FileStorageService storageService;
    private final MultithreadedCounterService counterService;

    // Текущее состояние (по умолчанию Класс #4 - Автомобиль: Мощность, Модель, Год выпуска)
    private ModelType currentModelType = ModelType.CAR;
    private CustomList<Object> currentList = new CustomArrayList<>();

    public enum ModelType {
        BUS("Автобус (Bus: Номер, Модель, Пробег)"),
        CAR("Автомобиль (Car: Мощность, Модель, Год выпуска)"),
        STUDENT("Студент (Student: Группа, Средний балл, Номер зачетки)"),
        USER("Пользователь (User: Имя, Пароль, Почта)"),
        BARREL("Бочка (Barrel: Объем, Хранимый материал, Материал)");

        private final String displayName;

        ModelType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    public ConsoleMenu() {
        this.scanner = new Scanner(System.in);
        this.reader = new InputReader(scanner);
        this.populationService = new DataPopulationService();
        this.storageService = new FileStorageService();
        this.counterService = new MultithreadedCounterService();
    }

    public void start() {
        printHeader();
        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = reader.readInt("Выберите пункт меню [0-9]: ", 0, 9);
            System.out.println();
            switch (choice) {
                case 1 -> chooseModelType();
                case 2 -> populateDataMenu();
                case 3 -> displayCurrentCollection();
                case 4 -> sortCollectionMenu();
                case 5 -> evenOnlySortMenu();
                case 6 -> searchElementMenu();
                case 7 -> multithreadedCountMenu();
                case 8 -> exportToFileMenu();
                case 9 -> runTestSuite();
                case 0 -> {
                    System.out.println("Выход из программы. До свидания!");
                    running = false;
                }
            }
            if (running) {
                System.out.println("\n------------------------------------------------------------\n");
            }
        }
    }

    private void printHeader() {
        System.out.println("============================================================");
        System.out.println("     СИСТЕМА СОРТИРОВКИ И ОБРАБОТКИ КАСТОМНЫХ ОБЪЕКТОВ      ");
        System.out.println("    (Strategy, Builder, CustomArrayList, Streams, MT)    ");
        System.out.println("============================================================");
    }

    private void printMainMenu() {
        System.out.printf("Текущая выбранная модель: [%s]\n", currentModelType.getDisplayName());
        System.out.printf("Элементов в текущей коллекции: %d\n", currentList.size());
        System.out.println("------------------------------------------------------------");
        System.out.println(" 1. Сменить тип модели (Автобус / Автомобиль / Студент / ...)");
        System.out.println(" 2. Заполнить коллекцию (Случайно / Из файла / Вручную)");
        System.out.println(" 3. Просмотреть текущую коллекцию");
        System.out.println(" 4. Отсортировать коллекцию (QuickSort / MergeSort / HeapSort)");
        System.out.println(" 5. [Доп. 1] Сортировка только четных элементов по числовому полю");
        System.out.println(" 6. Поиск элемента (Кастомный бинарный / линейный поиск)");
        System.out.println(" 7. [Доп. 4] Многопоточный подсчет вхождений элемента N");
        System.out.println(" 8. [Доп. 2] Записать / Дозаписать (Append) данные в файл");
        System.out.println(" 9. Запустить автоматические тесты (Unit-тесты всех модулей)");
        System.out.println(" 0. Выход из программы");
        System.out.println("------------------------------------------------------------");
    }

    private void chooseModelType() {
        System.out.println("=== ВЫБОР ДОМЕННОЙ МОДЕЛИ ===");
        ModelType[] types = ModelType.values();
        for (int i = 0; i < types.length; i++) {
            System.out.printf(" %d. %s\n", i + 1, types[i].getDisplayName());
        }
        int sel = reader.readInt("Выберите модель [1-" + types.length + "]: ", 1, types.length);
        currentModelType = types[sel - 1];
        currentList.clear();
        System.out.printf("Модель изменена на: %s. Коллекция очищена.\n", currentModelType.getDisplayName());
    }

    private void populateDataMenu() {
        System.out.println("=== ЗАПОЛНЕНИЕ КОЛЛЕКЦИИ (ЧЕРЕЗ СТРИМЫ И КАСТОМНЫЙ СПИСОК) ===");
        System.out.println(" 1. Сгенерировать случайные данные (Stream API)");
        System.out.println(" 2. Загрузить из текстового файла (Files.lines Stream)");
        System.out.println(" 3. Ввести данные вручную с клавиатуры (с валидацией)");
        System.out.println(" 0. Назад");

        int choice = reader.readInt("Выберите способ заполнения [0-3]: ", 0, 3);
        switch (choice) {
            case 1 -> populateRandom();
            case 2 -> populateFromFile();
            case 3 -> populateManual();
        }
    }

    private void populateRandom() {
        int count = reader.readInt("Введите количество элементов для генерации (1 .. 1 000 000): ", 1, 1_000_000);
        long start = System.currentTimeMillis();
        switch (currentModelType) {
            case BUS -> currentList = castList(populationService.generateRandomBuses(count));
            case CAR -> currentList = castList(populationService.generateRandomCars(count));
            case STUDENT -> currentList = castList(populationService.generateRandomStudents(count));
            case USER -> currentList = castList(populationService.generateRandomUsers(count));
            case BARREL -> currentList = castList(populationService.generateRandomBarrels(count));
        }
        long duration = System.currentTimeMillis() - start;
        System.out.printf("Успешно сгенерировано %d элементов через Stream API за %d мс.\n", currentList.size(), duration);
    }

    private void populateFromFile() {
        String defaultPath = switch (currentModelType) {
            case BUS -> "data/sample_buses.txt";
            case CAR -> "data/sample_cars.txt";
            case STUDENT -> "data/sample_students.txt";
            case USER -> "data/sample_users.txt";
            case BARREL -> "data/sample_barrels.txt";
        };
        System.out.printf("Введите путь к файлу (по умолчанию: %s): ", defaultPath);
        String inputPath = scanner.nextLine().trim();
        if (inputPath.isEmpty()) {
            inputPath = defaultPath;
        }

        Path path = Paths.get(inputPath);
        try {
            switch (currentModelType) {
                case BUS -> currentList = castList(populationService.loadFromFile(path, DataPopulationService::parseBus));
                case CAR -> currentList = castList(populationService.loadFromFile(path, DataPopulationService::parseCar));
                case STUDENT -> currentList = castList(populationService.loadFromFile(path, DataPopulationService::parseStudent));
                case USER -> currentList = castList(populationService.loadFromFile(path, DataPopulationService::parseUser));
                case BARREL -> currentList = castList(populationService.loadFromFile(path, DataPopulationService::parseBarrel));
            }
            System.out.printf("Успешно загружено и провалидировано %d элементов из файла: %s\n", currentList.size(), path.toAbsolutePath());
        } catch (Exception e) {
            System.err.println("Ошибка при чтении файла: " + e.getMessage());
        }
    }

    private void populateManual() {
        int count = reader.readInt("Сколько объектов вы хотите добавить вручную (1..100): ", 1, 100);
        for (int i = 0; i < count; i++) {
            System.out.printf("\n[Объект %d из %d]\n", i + 1, count);
            Object obj = switch (currentModelType) {
                case BUS -> reader.readBus();
                case CAR -> reader.readCar();
                case STUDENT -> reader.readStudent();
                case USER -> reader.readUser();
                case BARREL -> reader.readBarrel();
            };
            currentList.add(obj);
            System.out.println("Объект успешно добавлен!");
        }
        System.out.printf("\nВсего объектов в коллекции: %d\n", currentList.size());
    }

    private void displayCurrentCollection() {
        System.out.println("=== СОДЕРЖИМОЕ ТЕКУЩЕЙ КОЛЛЕКЦИИ ===");
        if (currentList.isEmpty()) {
            System.out.println("(коллекция пуста)");
            return;
        }
        int maxDisplay = Math.min(currentList.size(), 100);
        for (int i = 0; i < maxDisplay; i++) {
            System.out.printf("%4d. %s\n", i + 1, currentList.get(i));
        }
        if (currentList.size() > maxDisplay) {
            System.out.printf("... и еще %d элементов (выведены первые %d элементов)\n", currentList.size() - maxDisplay, maxDisplay);
        }
    }

    private void sortCollectionMenu() {
        if (currentList.isEmpty()) {
            System.out.println("Ошибка: Коллекция пуста. Сначала заполните её.");
            return;
        }

        SortStrategy<Object> strategy = selectSortStrategy();
        if (strategy == null) return;

        Comparator<Object> comparator = selectComparatorMenu();

        System.out.printf("Запуск сортировки [%s] (%d элементов)...\n", strategy.getName(), currentList.size());
        long start = System.nanoTime();
        strategy.sort(currentList, comparator);
        long elapsedNanos = System.nanoTime() - start;

        System.out.printf("Сортировка успешно завершена за %.3f мс (%d нс)!\n", elapsedNanos / 1_000_000.0, elapsedNanos);
        displayCurrentCollection();
    }

    private void evenOnlySortMenu() {
        if (currentList.isEmpty()) {
            System.out.println("Ошибка: Коллекция пуста. Сначала заполните её.");
            return;
        }

        ToIntFunction<Object> extractor = getNumericExtractorForCurrentModel();
        if (extractor == null) {
            System.out.println("Для текущей модели нет целочисленного числового поля.");
            return;
        }

        SortStrategy<Object> baseStrategy = selectSortStrategy();
        if (baseStrategy == null) return;

        EvenOddSortStrategy<Object> evenOddStrategy = new EvenOddSortStrategy<>(baseStrategy, extractor);
        Comparator<Object> comparator = (a, b) -> Integer.compare(extractor.applyAsInt(a), extractor.applyAsInt(b));

        System.out.println("\nКоллекция ДО сортировки:");
        displayCurrentCollection();

        long start = System.nanoTime();
        evenOddStrategy.sort(currentList, comparator);
        long elapsedNanos = System.nanoTime() - start;

        System.out.printf("\nСортировка [Доп. 1] завершена за %.3f мс (%d нс)!\n", elapsedNanos / 1_000_000.0, elapsedNanos);
        System.out.println("Коллекция ПОСЛЕ сортировки (четные отсортированы, нечетные на местах):");
        displayCurrentCollection();
    }

    private void searchElementMenu() {
        if (currentList.isEmpty()) {
            System.out.println("Ошибка: Коллекция пуста. Сначала заполните её.");
            return;
        }

        System.out.println("=== ПОИСК ЭЛЕМЕНТА ===");
        System.out.println(" 1. Бинарный поиск (требуется предварительно отсортированная коллекция)");
        System.out.println(" 2. Линейный поиск по образцу (находит все совпадения)");
        System.out.println(" 0. Назад");

        int choice = reader.readInt("Выберите тип поиска [0-2]: ", 0, 2);
        if (choice == 0) return;

        System.out.println("Введите образец для поиска:");
        Object target = switch (currentModelType) {
            case BUS -> reader.readBus();
            case CAR -> reader.readCar();
            case STUDENT -> reader.readStudent();
            case USER -> reader.readUser();
            case BARREL -> reader.readBarrel();
        };

        if (choice == 1) {
            @SuppressWarnings("unchecked")
            Comparator<Object> naturalCmp = (a, b) -> ((Comparable<Object>) a).compareTo(b);
            int index = CustomSearch.binarySearch(currentList, target, naturalCmp);
            if (index >= 0) {
                System.out.printf("Элемент найден на позиции #%d: %s\n", index + 1, currentList.get(index));
            } else {
                System.out.printf("Элемент не найден (точка вставки для сохранения порядка: #%d).\n", -(index + 1) + 1);
            }
        } else if (choice == 2) {
            CustomList<Object> found = CustomSearch.findAll(currentList, item -> item.equals(target));
            System.out.printf("Найдено совпадений: %d\n", found.size());
            for (int i = 0; i < found.size(); i++) {
                System.out.printf("  [%d] %s\n", i + 1, found.get(i));
            }
        }
    }

    private void multithreadedCountMenu() {
        if (currentList.isEmpty()) {
            System.out.println("Ошибка: Коллекция пуста. Сначала заполните её.");
            return;
        }

        System.out.println("=== [ДОП. 4] МНОГОПОТОЧНЫЙ ПОДСЧЕТ ВХОЖДЕНИЙ ЭЛЕМЕНТА N ===");
        System.out.println("1. Выбрать существующий элемент из коллекции в качестве искомого");
        System.out.println("2. Ввести новый элемент вручную");
        int subChoice = reader.readInt("Выберите вариант [1-2]: ", 1, 2);

        Object target;
        if (subChoice == 1) {
            int idx = reader.readInt(String.format("Введите индекс элемента (1..%d): ", currentList.size()), 1, currentList.size());
            target = currentList.get(idx - 1);
        } else {
            target = switch (currentModelType) {
                case BUS -> reader.readBus();
                case CAR -> reader.readCar();
                case STUDENT -> reader.readStudent();
                case USER -> reader.readUser();
                case BARREL -> reader.readBarrel();
            };
        }

        int threads = reader.readInt(String.format("Количество потоков (1..64, по умолчанию ядер %d): ",
                Runtime.getRuntime().availableProcessors()), 1, 64);

        System.out.printf("\nПоиск элемента: %s\n", target);
        MultithreadedCounterService.CountResult result = counterService.countOccurrences(currentList, target, threads);

        System.out.println("Хотите сохранить отчет о многопоточном подсчете в файл? (1 - Да, 0 - Нет): ");
        int save = reader.readInt("", 0, 1);
        if (save == 1) {
            try {
                Path path = Paths.get("data/counter_results.txt");
                storageService.appendReport(path, String.format("Поиск: %s\n%s", target, result.toString()));
                System.out.printf("Отчет успешно дозаписан в: %s\n", path.toAbsolutePath());
            } catch (IOException e) {
                System.err.println("Ошибка записи: " + e.getMessage());
            }
        }
    }

    private void exportToFileMenu() {
        if (currentList.isEmpty()) {
            System.out.println("Ошибка: Коллекция пуста. Сначала заполните её.");
            return;
        }

        System.out.println("=== [ДОП. 2] ЗАПИСЬ КОЛЛЕКЦИИ В ФАЙЛ (РЕЖИМ APPEND) ===");
        String defaultOut = "data/exported_data.txt";
        System.out.printf("Введите путь к файлу для добавления данных (по умолчанию: %s): ", defaultOut);
        String pathStr = scanner.nextLine().trim();
        if (pathStr.isEmpty()) {
            pathStr = defaultOut;
        }

        String title = reader.readString("Введите заголовок/комментарий к записи: ", true);
        if (title.isEmpty()) {
            title = "Экспорт " + currentModelType.name();
        }

        try {
            Path path = Paths.get(pathStr);
            storageService.appendCollection(path, currentList, title);
            System.out.printf("Коллекция (%d элементов) успешно дозаписана в файл: %s\n", currentList.size(), path.toAbsolutePath());
        } catch (IOException e) {
            System.err.println("Ошибка при записи в файл: " + e.getMessage());
        }
    }

    private void runTestSuite() {
        System.out.println("=== ЗАПУСК ПАКЕТА АВТОМАТИЧЕСКИХ ТЕСТОВ ===");
        com.sorting.TestRunner.runAllTests();
    }

    private SortStrategy<Object> selectSortStrategy() {
        System.out.println("--- Выбор алгоритма сортировки (Паттерн Стратегия) ---");
        System.out.println(" 1. QuickSort (Быстрая сортировка с медианой 3 и разбиением Хоара)");
        System.out.println(" 2. MergeSort (Стабильная сортировка слиянием)");
        System.out.println(" 3. HeapSort (Пирамидальная сортировка in-place)");
        System.out.println(" 0. Отмена");

        int choice = reader.readInt("Выберите алгоритм [0-3]: ", 0, 3);
        return switch (choice) {
            case 1 -> new QuickSortStrategy<>();
            case 2 -> new MergeSortStrategy<>();
            case 3 -> new HeapSortStrategy<>();
            default -> null;
        };
    }

    private Comparator<Object> selectComparatorMenu() {
        System.out.println("--- Выбор режима сравнения ---");
        System.out.println(" 1. Базовый порядок (Comparable по всем 3 полям)");
        System.out.println(" 2. Кастомный порядок по первому полю");
        System.out.println(" 3. Кастомный порядок по второму полю");
        System.out.println(" 4. Кастомный порядок по третьему полю");

        int choice = reader.readInt("Выберите режим [1-4]: ", 1, 4);
        if (choice == 1) {
            return (a, b) -> ((Comparable<Object>) a).compareTo(b);
        }

        return switch (currentModelType) {
            case BUS -> switch (choice) {
                case 2 -> (a, b) -> ((Bus) a).getNumber().compareToIgnoreCase(((Bus) b).getNumber());
                case 3 -> (a, b) -> ((Bus) a).getModel().compareToIgnoreCase(((Bus) b).getModel());
                case 4 -> (a, b) -> Integer.compare(((Bus) a).getMileage(), ((Bus) b).getMileage());
                default -> (a, b) -> ((Comparable<Object>) a).compareTo(b);
            };
            case CAR -> switch (choice) {
                case 2 -> (a, b) -> Integer.compare(((Car) a).getPower(), ((Car) b).getPower());
                case 3 -> (a, b) -> ((Car) a).getModel().compareToIgnoreCase(((Car) b).getModel());
                case 4 -> (a, b) -> Integer.compare(((Car) a).getYear(), ((Car) b).getYear());
                default -> (a, b) -> ((Comparable<Object>) a).compareTo(b);
            };
            case STUDENT -> switch (choice) {
                case 2 -> (a, b) -> ((Student) a).getGroupNumber().compareToIgnoreCase(((Student) b).getGroupNumber());
                case 3 -> (a, b) -> Double.compare(((Student) a).getGpa(), ((Student) b).getGpa());
                case 4 -> (a, b) -> Integer.compare(((Student) a).getRecordBookNumber(), ((Student) b).getRecordBookNumber());
                default -> (a, b) -> ((Comparable<Object>) a).compareTo(b);
            };
            case USER -> switch (choice) {
                case 2 -> (a, b) -> ((User) a).getName().compareToIgnoreCase(((User) b).getName());
                case 3 -> (a, b) -> ((User) a).getPassword().compareTo(((User) b).getPassword());
                case 4 -> (a, b) -> ((User) a).getEmail().compareToIgnoreCase(((User) b).getEmail());
                default -> (a, b) -> ((Comparable<Object>) a).compareTo(b);
            };
            case BARREL -> switch (choice) {
                case 2 -> (a, b) -> Double.compare(((Barrel) a).getVolume(), ((Barrel) b).getVolume());
                case 3 -> (a, b) -> ((Barrel) a).getStoredMaterial().compareToIgnoreCase(((Barrel) b).getStoredMaterial());
                case 4 -> (a, b) -> ((Barrel) a).getMaterial().compareToIgnoreCase(((Barrel) b).getMaterial());
                default -> (a, b) -> ((Comparable<Object>) a).compareTo(b);
            };
        };
    }

    private ToIntFunction<Object> getNumericExtractorForCurrentModel() {
        return switch (currentModelType) {
            case BUS -> obj -> ((Bus) obj).getMileage();
            case CAR -> obj -> ((Car) obj).getPower();
            case STUDENT -> obj -> ((Student) obj).getRecordBookNumber();
            case BARREL -> obj -> (int) ((Barrel) obj).getVolume();
            case USER -> null;
        };
    }

    @SuppressWarnings("unchecked")
    private static <T> CustomList<Object> castList(CustomList<T> list) {
        CustomList<Object> result = new CustomArrayList<>(list.size());
        for (T item : list) {
            result.add(item);
        }
        return result;
    }
}
