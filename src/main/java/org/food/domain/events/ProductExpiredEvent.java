package org.food.domain.events;

import java.time.LocalDateTime;

public class ProductExpiredEvent extends DomainEvent {
    private final String productId;
    private final String restaurantId;
    private final LocalDateTime expiryDate;
    private final int quantity;

    public ProductExpiredEvent(String productId, String restaurantId,
                               LocalDateTime expiryDate, int quantity) {
        this.productId = productId;
        this.restaurantId = restaurantId;
        this.expiryDate = expiryDate;
        this.quantity = quantity;
    }

    public String getProductId() { return productId; }
    public String getRestaurantId() { return restaurantId; }
    public LocalDateTime getExpiryDate() { return expiryDate; }
    public int getQuantity() { return quantity; }
}
