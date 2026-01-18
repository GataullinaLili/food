package org.food.cqrs;

import java.time.LocalDateTime;

class OrderCreatedEvent extends CustomerOrderEvent {
    private final String orderId;
    private final String restaurantId;
    private final String customerId;
    private final LocalDateTime createdAt;

    public OrderCreatedEvent(String orderId, String restaurantId, String customerId, LocalDateTime createdAt) {
        this.orderId = orderId;
        this.restaurantId = restaurantId;
        this.customerId = customerId;
        this.createdAt = createdAt;
    }

    public String getOrderId() { return orderId; }
    public String getRestaurantId() { return restaurantId; }
    public String getCustomerId() { return customerId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}