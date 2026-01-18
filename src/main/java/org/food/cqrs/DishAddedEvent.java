package org.food.cqrs;

import org.food.cqrs.CustomerOrderEvent;

class DishAddedEvent extends CustomerOrderEvent {
    private final String orderId;
    private final String dishId;
    private final String dishName;
    private final int quantity;
    private final double price;

    public DishAddedEvent(String orderId, String dishId, String dishName, int quantity, double price) {
        this.orderId = orderId;
        this.dishId = dishId;
        this.dishName = dishName;
        this.quantity = quantity;
        this.price = price;
    }

    public String getOrderId() { return orderId; }
    public String getDishId() { return dishId; }
    public String getDishName() { return dishName; }
    public int getQuantity() { return quantity; }
    public double getPrice() { return price; }
}
