package org.food.cqrs;
class CompleteOrderCommand extends CustomerOrderCommand {
    private final String orderId;

    public CompleteOrderCommand(String orderId) {
        this.orderId = orderId;
    }

    public String getOrderId() { return orderId; }
}