package org.food.cqrs;
class OrderStatusChangedEvent extends CustomerOrderEvent {
    private final String orderId;
    private final String oldStatus;
    private final String newStatus;

    public OrderStatusChangedEvent(String orderId, String oldStatus, String newStatus) {
        this.orderId = orderId;
        this.oldStatus = oldStatus;
        this.newStatus = newStatus;
    }

    public String getOrderId() { return orderId; }
    public String getOldStatus() { return oldStatus; }
    public String getNewStatus() { return newStatus; }
}