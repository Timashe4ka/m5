package com.sorting.model;

import com.sorting.validation.Validator;

import java.util.Objects;

/**
 * Модель Автобуса:
 * 1. Номер (number)
 * 2. Модель (model)
 * 3. Пробег (mileage)
 *
 * Базовая сортировка (Comparable) реализована последовательно по всем 3 полям.
 */
public final class Bus implements Comparable<Bus> {
    private final String number;
    private final String model;
    private final int mileage;

    private Bus(Builder builder) {
        this.number = builder.number;
        this.model = builder.model;
        this.mileage = builder.mileage;
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getNumber() {
        return number;
    }

    public String getModel() {
        return model;
    }

    public int getMileage() {
        return mileage;
    }

    @Override
    public int compareTo(Bus other) {
        if (other == null) {
            return 1;
        }
        int cmp1 = this.number.compareToIgnoreCase(other.number);
        if (cmp1 != 0) {
            return cmp1;
        }
        int cmp2 = this.model.compareToIgnoreCase(other.model);
        if (cmp2 != 0) {
            return cmp2;
        }
        return Integer.compare(this.mileage, other.mileage);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Bus bus = (Bus) o;
        return mileage == bus.mileage &&
                number.equalsIgnoreCase(bus.number) &&
                model.equalsIgnoreCase(bus.model);
    }

    @Override
    public int hashCode() {
        return Objects.hash(number.toLowerCase(), model.toLowerCase(), mileage);
    }

    @Override
    public String toString() {
        return String.format("Bus{number='%s', model='%s', mileage=%d}", number, model, mileage);
    }

    public static class Builder {
        private String number;
        private String model;
        private Integer mileage;

        public Builder number(String number) {
            this.number = number != null ? number.trim() : null;
            return this;
        }

        public Builder model(String model) {
            this.model = model != null ? model.trim() : null;
            return this;
        }

        public Builder mileage(int mileage) {
            this.mileage = mileage;
            return this;
        }

        public Bus build() {
            Validator.requireNotBlank(number, "number (номер автобуса)");
            Validator.requireNotBlank(model, "model (модель автобуса)");
            if (mileage == null) {
                Validator.requireNonNegative(-1, "mileage (пробег)");
            } else {
                Validator.requireNonNegative(mileage, "mileage (пробег)");
            }
            return new Bus(this);
        }
    }
}
