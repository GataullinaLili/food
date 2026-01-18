package org.food.cqrs;
class DishPreparedEvent extends CustomerOrderEvent {
    private final String orderId;
    private final String dishId;

    public DishPreparedEvent(String orderId, String dishId) {
        this.orderId = orderId;
        this.dishId = dishId;
    }

    public String getOrderId() { return orderId; }
    public String getDishId() { return dishId; }
}