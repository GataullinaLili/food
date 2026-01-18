package org.food.domain.events;

import java.time.LocalDateTime;
import java.util.UUID;

public class OrderCreatedEvent extends DomainEvent {
    private final String orderId;
    private final String restaurantId;
    private final double totalAmount;

    public OrderCreatedEvent(String orderId, String restaurantId, double totalAmount) {
        this.orderId = orderId;
        this.restaurantId = restaurantId;
        this.totalAmount = totalAmount;
    }

    public String getOrderId() { return orderId; }
    public String getRestaurantId() { return restaurantId; }
    public double getTotalAmount() { return totalAmount; }
}
