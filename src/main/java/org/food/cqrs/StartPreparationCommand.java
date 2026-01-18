package org.food.cqrs;
class StartPreparationCommand extends CustomerOrderCommand {
    private final String orderId;

    public StartPreparationCommand(String orderId) {
        this.orderId = orderId;
    }

    public String getOrderId() { return orderId; }
}
