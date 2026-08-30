package com.sorting.model;

import com.sorting.validation.Validator;

import java.util.Objects;

/**
 * Модель Студента:
 * 1. Номер группы (groupNumber)
 * 2. Средний балл (gpa)
 * 3. Номер зачетной книжки (recordBookNumber)
 *
 * Базовая сортировка (Comparable) реализована последовательно по всем 3 полям.
 */
public final class Student implements Comparable<Student> {
    private final String groupNumber;
    private final double gpa;
    private final int recordBookNumber;

    private Student(Builder builder) {
        this.groupNumber = builder.groupNumber;
        this.gpa = builder.gpa;
        this.recordBookNumber = builder.recordBookNumber;
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getGroupNumber() {
        return groupNumber;
    }

    public double getGpa() {
        return gpa;
    }

    public int getRecordBookNumber() {
        return recordBookNumber;
    }

    @Override
    public int compareTo(Student other) {
        if (other == null) {
            return 1;
        }
        int cmp1 = this.groupNumber.compareToIgnoreCase(other.groupNumber);
        if (cmp1 != 0) {
            return cmp1;
        }
        int cmp2 = Double.compare(this.gpa, other.gpa);
        if (cmp2 != 0) {
            return cmp2;
        }
        return Integer.compare(this.recordBookNumber, other.recordBookNumber);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Student student = (Student) o;
        return Double.compare(student.gpa, gpa) == 0 &&
                recordBookNumber == student.recordBookNumber &&
                groupNumber.equalsIgnoreCase(student.groupNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(groupNumber.toLowerCase(), gpa, recordBookNumber);
    }

    @Override
    public String toString() {
        return String.format("Student{group='%s', gpa=%.2f, recordBook=%d}", groupNumber, gpa, recordBookNumber);
    }

    public static class Builder {
        private String groupNumber;
        private Double gpa;
        private Integer recordBookNumber;

        public Builder groupNumber(String groupNumber) {
            this.groupNumber = groupNumber != null ? groupNumber.trim() : null;
            return this;
        }

        public Builder gpa(double gpa) {
            this.gpa = gpa;
            return this;
        }

        public Builder recordBookNumber(int recordBookNumber) {
            this.recordBookNumber = recordBookNumber;
            return this;
        }

        public Student build() {
            Validator.requireNotBlank(groupNumber, "groupNumber (номер группы)");
            if (gpa == null) {
                Validator.requireInRange(-1.0, 0.0, 5.0, "gpa (средний балл)");
            } else {
                Validator.requireInRange(gpa, 0.0, 5.0, "gpa (средний балл)");
            }
            if (recordBookNumber == null) {
                Validator.requirePositive(0, "recordBookNumber (номер зачетки)");
            } else {
                Validator.requirePositive(recordBookNumber, "recordBookNumber (номер зачетки)");
            }
            return new Student(this);
        }
    }
}
