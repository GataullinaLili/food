package org.food.domain.valueobjects;

import java.time.LocalDate;
import java.util.Objects;

// Срок годности
public class ExpiryDate {
    private final LocalDate date;

    public ExpiryDate(LocalDate date) {
        if (date == null) {
            throw new IllegalArgumentException("Дата не может быть null");
        }
        if (date.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Срок годности не может быть в прошлом");
        }
        this.date = date;
    }

    public LocalDate getDate() {
        return date;
    }

    public boolean isExpired() {
        return date.isBefore(LocalDate.now());
    }

    public boolean willExpireWithinDays(int days) {
        LocalDate threshold = LocalDate.now().plusDays(days);
        return date.isBefore(threshold) || date.isEqual(threshold);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ExpiryDate that = (ExpiryDate) o;
        return date.equals(that.date);
    }

    @Override
    public int hashCode() {
        return Objects.hash(date);
    }

    @Override
    public String toString() {
        return date.toString();
    }
}



