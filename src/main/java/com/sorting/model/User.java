package com.sorting.model;

import com.sorting.validation.Validator;

import java.util.Objects;

/**
 * Модель Пользователя:
 * 1. Имя (name)
 * 2. Пароль (password)
 * 3. Почта (email)
 *
 * Базовая сортировка (Comparable) реализована последовательно по всем 3 полям.
 */
public final class User implements Comparable<User> {
    private final String name;
    private final String password;
    private final String email;

    private User(Builder builder) {
        this.name = builder.name;
        this.password = builder.password;
        this.email = builder.email;
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getName() {
        return name;
    }

    public String getPassword() {
        return password;
    }

    public String getEmail() {
        return email;
    }

    @Override
    public int compareTo(User other) {
        if (other == null) {
            return 1;
        }
        int cmp1 = this.name.compareToIgnoreCase(other.name);
        if (cmp1 != 0) {
            return cmp1;
        }
        int cmp2 = this.email.compareToIgnoreCase(other.email);
        if (cmp2 != 0) {
            return cmp2;
        }
        return this.password.compareTo(other.password);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return name.equalsIgnoreCase(user.name) &&
                email.equalsIgnoreCase(user.email) &&
                password.equals(user.password);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name.toLowerCase(), email.toLowerCase(), password);
    }

    @Override
    public String toString() {
        return String.format("User{name='%s', email='%s', password='%s'}", name, email, "******");
    }

    public static class Builder {
        private String name;
        private String password;
        private String email;

        public Builder name(String name) {
            this.name = name != null ? name.trim() : null;
            return this;
        }

        public Builder password(String password) {
            this.password = password != null ? password.trim() : null;
            return this;
        }

        public Builder email(String email) {
            this.email = email != null ? email.trim() : null;
            return this;
        }

        public User build() {
            Validator.requireNotBlank(name, "name (имя пользователя)");
            Validator.requireMinLength(password, 4, "password (пароль)");
            Validator.requireValidEmail(email, "email (электронная почта)");
            return new User(this);
        }
    }
}
