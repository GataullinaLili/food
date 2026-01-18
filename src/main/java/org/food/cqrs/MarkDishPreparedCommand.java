package org.food.cqrs;
class MarkDishPreparedCommand extends CustomerOrderCommand {
    private final String orderId;
    private final String dishId;

    public MarkDishPreparedCommand(String orderId, String dishId) {
        this.orderId = orderId;
        this.dishId = dishId;
    }

    public String getOrderId() { return orderId; }
    public String getDishId() { return dishId; }
}