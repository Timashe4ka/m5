package com.sorting;

import com.sorting.model.*;
import com.sorting.validation.ValidationException;

/**
 * Тесты для паттерна Builder, валидации и 3-полевого сравнения моделей.
 */
public class ModelBuilderTest {

    public static void run() {
        testBusValidAndInvalid();
        testCarValidAndInvalid();
        testStudentValidAndInvalid();
        testUserValidAndInvalid();
        testBarrelValidAndInvalid();
        testThreeFieldComparison();
    }

    private static void testBusValidAndInvalid() {
        Bus bus = Bus.builder().number("A100AA77").model("MAN").mileage(50000).build();
        Assert.assertEquals("A100AA77", bus.getNumber(), "Номер автобуса должен совпадать");
        Assert.assertEquals("MAN", bus.getModel(), "Модель автобуса должна совпадать");
        Assert.assertEquals(50000, bus.getMileage(), "Пробег должен совпадать");

        Assert.assertThrows(ValidationException.class, () ->
                Bus.builder().number("").model("MAN").mileage(100).build(), "Пустой номер должен вызывать ошибку");
        Assert.assertThrows(ValidationException.class, () ->
                Bus.builder().number("A100AA77").model("MAN").mileage(-1).build(), "Отрицательный пробег должен вызывать ошибку");
    }

    private static void testCarValidAndInvalid() {
        Car car = Car.builder().power(450).model("Porsche 911").year(2022).build();
        Assert.assertEquals(450, car.getPower(), "Мощность должна совпадать");
        Assert.assertEquals("Porsche 911", car.getModel(), "Модель должна совпадать");
        Assert.assertEquals(2022, car.getYear(), "Год должен совпадать");

        Assert.assertThrows(ValidationException.class, () ->
                Car.builder().power(0).model("BMW").year(2020).build(), "Мощность <= 0 недопустима");
        Assert.assertThrows(ValidationException.class, () ->
                Car.builder().power(200).model("BMW").year(1800).build(), "Год до 1886 недопустим");
    }

    private static void testStudentValidAndInvalid() {
        Student student = Student.builder().groupNumber("ИТ-401").gpa(4.75).recordBookNumber(102030).build();
        Assert.assertEquals("ИТ-401", student.getGroupNumber(), "Группа должна совпадать");
        Assert.assertEquals(4.75, student.getGpa(), 0.001, "GPA должен совпадать");
        Assert.assertEquals(102030, student.getRecordBookNumber(), "Зачетка должна совпадать");

        Assert.assertThrows(ValidationException.class, () ->
                Student.builder().groupNumber("").gpa(4.0).recordBookNumber(100).build(), "Пустая группа недопустима");
        Assert.assertThrows(ValidationException.class, () ->
                Student.builder().groupNumber("ИТ-401").gpa(5.5).recordBookNumber(100).build(), "GPA > 5.0 недопустим");
    }

    private static void testUserValidAndInvalid() {
        User user = User.builder().name("Alex").password("secret123").email("alex@example.com").build();
        Assert.assertEquals("Alex", user.getName(), "Имя должно совпадать");
        Assert.assertEquals("alex@example.com", user.getEmail(), "Email должен совпадать");

        Assert.assertThrows(ValidationException.class, () ->
                User.builder().name("Alex").password("123").email("alex@example.com").build(), "Пароль < 4 символов недопустим");
        Assert.assertThrows(ValidationException.class, () ->
                User.builder().name("Alex").password("secret").email("invalid-email").build(), "Некорректный email недопустим");
    }

    private static void testBarrelValidAndInvalid() {
        Barrel barrel = Barrel.builder().volume(200.0).storedMaterial("Нефть").material("Сталь").build();
        Assert.assertEquals(200.0, barrel.getVolume(), 0.001, "Объем должен совпадать");

        Assert.assertThrows(ValidationException.class, () ->
                Barrel.builder().volume(-5.0).storedMaterial("Нефть").material("Сталь").build(), "Объем <= 0 недопустим");
    }

    private static void testThreeFieldComparison() {
        // Проверка последовательного 3-полевого сравнения (field1 -> field2 -> field3)
        Bus b1 = Bus.builder().number("A100AA").model("MAN").mileage(100).build();
        Bus b2 = Bus.builder().number("A100AA").model("MAN").mileage(200).build();
        Bus b3 = Bus.builder().number("A100AA").model("Volvo").mileage(50).build();
        Bus b4 = Bus.builder().number("B100AA").model("MAN").mileage(10).build();

        Assert.assertTrue(b1.compareTo(b2) < 0, "b1 < b2 из-за пробега");
        Assert.assertTrue(b1.compareTo(b3) < 0, "b1 < b3 из-за модели");
        Assert.assertTrue(b3.compareTo(b4) < 0, "b3 < b4 из-за номера");
    }
}
