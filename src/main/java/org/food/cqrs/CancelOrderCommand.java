package org.food.cqrs;
class CancelOrderCommand extends CustomerOrderCommand {
    private final String orderId;

    public CancelOrderCommand(String orderId) {
        this.orderId = orderId;
    }

    public String getOrderId() { return orderId; }
}