package org.food.domain.valueobjects;

import java.util.Objects;

// Статус заказа
public class OrderStatus {
    private final String value;

    private OrderStatus(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static final OrderStatus CREATED = new OrderStatus("CREATED");
    public static final OrderStatus CONFIRMED = new OrderStatus("CONFIRMED");
    public static final OrderStatus IN_PROGRESS = new OrderStatus("IN_PROGRESS");
    public static final OrderStatus DELIVERED = new OrderStatus("DELIVERED");
    public static final OrderStatus CANCELLED = new OrderStatus("CANCELLED");
    public static final OrderStatus COMPLETED = new OrderStatus("COMPLETED");

    public static OrderStatus fromString(String value) {
        switch (value.toUpperCase()) {
            case "CREATED": return CREATED;
            case "CONFIRMED": return CONFIRMED;
            case "IN_PROGRESS": return IN_PROGRESS;
            case "DELIVERED": return DELIVERED;
            case "CANCELLED": return CANCELLED;
            case "COMPLETED": return COMPLETED;
            default: throw new IllegalArgumentException("Неизвестный статус: " + value);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        OrderStatus that = (OrderStatus) o;
        return value.equals(that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
