package org.food.cqrs;

import java.time.LocalDateTime;
import java.util.*;

public class CustomerOrderAggregate {
    private final String id;
    private final String restaurantId;
    private final String customerId;
    private final LocalDateTime createdAt;
    private String status; // CREATED, PREPARING, READY, COMPLETED, CANCELLED
    private final Map<String, OrderItem> items;
    private double totalAmount;
    private LocalDateTime updatedAt;

    public static class OrderItem {
        private final String dishId;
        private final String dishName;
        private final double price;
        private int quantity;
        private boolean prepared;

        public OrderItem(String dishId, String dishName, double price, int quantity) {
            this.dishId = dishId;
            this.dishName = dishName;
            this.price = price;
            this.quantity = quantity;
            this.prepared = false;
        }

        public String getDishId() { return dishId; }
        public String getDishName() { return dishName; }
        public double getPrice() { return price; }
        public int getQuantity() { return quantity; }
        public boolean isPrepared() { return prepared; }
        public double getSubtotal() { return price * quantity; }

        public void updateQuantity(int newQuantity) {
            if (newQuantity < 0) {
                throw new IllegalArgumentException("Количество не может быть отрицательным");
            }
            this.quantity = newQuantity;
        }

        public void markPrepared() {
            this.prepared = true;
        }
    }

    public CustomerOrderAggregate(String id, String restaurantId, String customerId) {
        this.id = id;
        this.restaurantId = restaurantId;
        this.customerId = customerId;
        this.createdAt = LocalDateTime.now();
        this.status = "CREATED";
        this.items = new HashMap<>();
        this.totalAmount = 0.0;
        this.updatedAt = LocalDateTime.now();
    }

    // Команды и бизнес-правила
    public void addDish(String dishId, String dishName, double price, int quantity) {
        if (!"CREATED".equals(status)) {
            throw new IllegalStateException("Нельзя добавлять блюда в заказ со статусом: " + status);
        }

        if (quantity <= 0) {
            throw new IllegalArgumentException("Количество должно быть положительным");
        }

        if (items.containsKey(dishId)) {
            OrderItem existing = items.get(dishId);
            existing.updateQuantity(existing.getQuantity() + quantity);
        } else {
            items.put(dishId, new OrderItem(dishId, dishName, price, quantity));
        }

        recalculateTotal();
        updatedAt = LocalDateTime.now();
    }

    public void removeDish(String dishId, int quantity) {
        if (!items.containsKey(dishId)) {
            throw new IllegalArgumentException("Блюдо не найдено в заказе");
        }

        OrderItem item = items.get(dishId);
        if (quantity >= item.getQuantity()) {
            items.remove(dishId);
        } else {
            item.updateQuantity(item.getQuantity() - quantity);
        }

        recalculateTotal();
        updatedAt = LocalDateTime.now();
    }

    public void updateDishQuantity(String dishId, int newQuantity) {
        if (!items.containsKey(dishId)) {
            throw new IllegalArgumentException("Блюдо не найдено в заказе");
        }

        if (newQuantity <= 0) {
            items.remove(dishId);
        } else {
            items.get(dishId).updateQuantity(newQuantity);
        }

        recalculateTotal();
        updatedAt = LocalDateTime.now();
    }

    public void startPreparation() {
        if (!"CREATED".equals(status)) {
            throw new IllegalStateException("Заказ можно начать готовить только из статуса CREATED");
        }
        this.status = "PREPARING";
        updatedAt = LocalDateTime.now();
    }

    public void markDishPrepared(String dishId) {
        if (!"PREPARING".equals(status)) {
            throw new IllegalStateException("Можно отмечать готовность только в статусе PREPARING");
        }

        if (!items.containsKey(dishId)) {
            throw new IllegalArgumentException("Блюдо не найдено в заказе");
        }

        items.get(dishId).markPrepared();

        // Если все блюда готовы, автоматически переводим в READY
        boolean allPrepared = items.values().stream().allMatch(OrderItem::isPrepared);
        if (allPrepared) {
            this.status = "READY";
        }

        updatedAt = LocalDateTime.now();
    }

    public void completeOrder() {
        if (!"READY".equals(status)) {
            throw new IllegalStateException("Заказ можно завершить только в статусе READY");
        }
        this.status = "COMPLETED";
        updatedAt = LocalDateTime.now();
    }

    public void cancelOrder() {
        if ("COMPLETED".equals(status) || "CANCELLED".equals(status)) {
            throw new IllegalStateException("Нельзя отменить завершенный или отмененный заказ");
        }
        this.status = "CANCELLED";
        updatedAt = LocalDateTime.now();
    }

    private void recalculateTotal() {
        this.totalAmount = items.values().stream()
                .mapToDouble(OrderItem::getSubtotal)
                .sum();
    }

    // Геттеры
    public String getId() { return id; }
    public String getRestaurantId() { return restaurantId; }
    public String getCustomerId() { return customerId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public String getStatus() { return status; }
    public Map<String, OrderItem> getItems() { return new HashMap<>(items); }
    public double getTotalAmount() { return totalAmount; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    public int getTotalItems() {
        return items.values().stream().mapToInt(OrderItem::getQuantity).sum();
    }
}