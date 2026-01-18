package org.food.cqrs;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Модели для запросной стороны
class OrderView {
    private final String id;
    private final String restaurantId;
    private final String customerId;
    private final LocalDateTime createdAt;
    private String status;
    private double totalAmount;
    private int totalItems;
    private LocalDateTime updatedAt;
    private final List<OrderItemView> items;

    public OrderView(String id, String restaurantId, String customerId,
                     LocalDateTime createdAt, String status, double totalAmount) {
        this.id = id;
        this.restaurantId = restaurantId;
        this.customerId = customerId;
        this.createdAt = createdAt;
        this.status = status;
        this.totalAmount = totalAmount;
        this.totalItems = 0;
        this.updatedAt = createdAt;
        this.items = new ArrayList<>();
    }

    // Геттеры
    public String getId() { return id; }
    public String getRestaurantId() { return restaurantId; }
    public String getCustomerId() { return customerId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public String getStatus() { return status; }
    public double getTotalAmount() { return totalAmount; }
    public int getTotalItems() { return totalItems; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public List<OrderItemView> getItems() { return new ArrayList<>(items); }

    // Методы для обновления
    public void addItem(OrderItemView item) {
        items.removeIf(i -> i.getDishId().equals(item.getDishId()));
        items.add(item);
        recalculate();
    }

    public void updateItemQuantity(String dishId, int quantity) {
        items.stream()
                .filter(item -> item.getDishId().equals(dishId))
                .findFirst()
                .ifPresent(item -> {
                    item.setQuantity(quantity);
                    if (quantity <= 0) {
                        items.remove(item);
                    }
                    recalculate();
                });
    }

    public void markItemPrepared(String dishId) {
        items.stream()
                .filter(item -> item.getDishId().equals(dishId))
                .findFirst()
                .ifPresent(item -> item.setPrepared(true));
    }

    public void updateStatus(String newStatus) {
        this.status = newStatus;
        this.updatedAt = LocalDateTime.now();
    }

    private void recalculate() {
        this.totalAmount = items.stream()
                .mapToDouble(OrderItemView::getSubtotal)
                .sum();
        this.totalItems = items.stream()
                .mapToInt(OrderItemView::getQuantity)
                .sum();
        this.updatedAt = LocalDateTime.now();
    }
}

