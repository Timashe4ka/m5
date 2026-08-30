package com.sorting.model;

import com.sorting.validation.Validator;

import java.util.Objects;

/**
 * Модель Бочки:
 * 1. Объем (volume, литры)
 * 2. Хранимый материал (storedMaterial)
 * 3. Материал из которого изготовлена (material)
 *
 * Базовая сортировка (Comparable) реализована последовательно по всем 3 полям.
 */
public final class Barrel implements Comparable<Barrel> {
    private final double volume;
    private final String storedMaterial;
    private final String material;

    private Barrel(Builder builder) {
        this.volume = builder.volume;
        this.storedMaterial = builder.storedMaterial;
        this.material = builder.material;
    }

    public static Builder builder() {
        return new Builder();
    }

    public double getVolume() {
        return volume;
    }

    public String getStoredMaterial() {
        return storedMaterial;
    }

    public String getMaterial() {
        return material;
    }

    @Override
    public int compareTo(Barrel other) {
        if (other == null) {
            return 1;
        }
        int cmp1 = Double.compare(this.volume, other.volume);
        if (cmp1 != 0) {
            return cmp1;
        }
        int cmp2 = this.storedMaterial.compareToIgnoreCase(other.storedMaterial);
        if (cmp2 != 0) {
            return cmp2;
        }
        return this.material.compareToIgnoreCase(other.material);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Barrel barrel = (Barrel) o;
        return Double.compare(barrel.volume, volume) == 0 &&
                storedMaterial.equalsIgnoreCase(barrel.storedMaterial) &&
                material.equalsIgnoreCase(barrel.material);
    }

    @Override
    public int hashCode() {
        return Objects.hash(volume, storedMaterial.toLowerCase(), material.toLowerCase());
    }

    @Override
    public String toString() {
        return String.format("Barrel{volume=%.2f, storedMaterial='%s', material='%s'}", volume, storedMaterial, material);
    }

    public static class Builder {
        private Double volume;
        private String storedMaterial;
        private String material;

        public Builder volume(double volume) {
            this.volume = volume;
            return this;
        }

        public Builder storedMaterial(String storedMaterial) {
            this.storedMaterial = storedMaterial != null ? storedMaterial.trim() : null;
            return this;
        }

        public Builder material(String material) {
            this.material = material != null ? material.trim() : null;
            return this;
        }

        public Barrel build() {
            if (volume == null) {
                Validator.requirePositive(0.0, "volume (объем)");
            } else {
                Validator.requirePositive(volume, "volume (объем)");
            }
            Validator.requireNotBlank(storedMaterial, "storedMaterial (хранимый материал)");
            Validator.requireNotBlank(material, "material (материал бочки)");
            return new Barrel(this);
        }
    }
}
