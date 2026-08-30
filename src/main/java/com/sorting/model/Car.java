package com.sorting.model;

import com.sorting.validation.Validator;

import java.util.Objects;

/**
 * Модель Автомобиля:
 * 1. Мощность (power, л.с.)
 * 2. Модель (model)
 * 3. Год производства (year)
 *
 * Базовая сортировка (Comparable) реализована последовательно по всем 3 полям.
 */
public final class Car implements Comparable<Car> {
    private final int power;
    private final String model;
    private final int year;

    private Car(Builder builder) {
        this.power = builder.power;
        this.model = builder.model;
        this.year = builder.year;
    }

    public static Builder builder() {
        return new Builder();
    }

    public int getPower() {
        return power;
    }

    public String getModel() {
        return model;
    }

    public int getYear() {
        return year;
    }

    @Override
    public int compareTo(Car other) {
        if (other == null) {
            return 1;
        }
        int cmp1 = Integer.compare(this.power, other.power);
        if (cmp1 != 0) {
            return cmp1;
        }
        int cmp2 = this.model.compareToIgnoreCase(other.model);
        if (cmp2 != 0) {
            return cmp2;
        }
        return Integer.compare(this.year, other.year);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Car car = (Car) o;
        return power == car.power &&
                year == car.year &&
                model.equalsIgnoreCase(car.model);
    }

    @Override
    public int hashCode() {
        return Objects.hash(power, model.toLowerCase(), year);
    }

    @Override
    public String toString() {
        return String.format("Car{power=%d, model='%s', year=%d}", power, model, year);
    }

    public static class Builder {
        private Integer power;
        private String model;
        private Integer year;

        public Builder power(int power) {
            this.power = power;
            return this;
        }

        public Builder model(String model) {
            this.model = model != null ? model.trim() : null;
            return this;
        }

        public Builder year(int year) {
            this.year = year;
            return this;
        }

        public Car build() {
            if (power == null) {
                Validator.requirePositive(0, "power (мощность)");
            } else {
                Validator.requirePositive(power, "power (мощность)");
            }
            Validator.requireNotBlank(model, "model (модель автомобиля)");
            if (year == null) {
                Validator.requireInRange(0, 1886, 2030, "year (год выпуска)");
            } else {
                Validator.requireInRange(year, 1886, 2030, "year (год выпуска)");
            }
            return new Car(this);
        }
    }
}
