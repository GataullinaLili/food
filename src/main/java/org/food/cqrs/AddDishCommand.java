package org.food.cqrs;
import org.food.cqrs.CustomerOrderCommand;

class AddDishCommand extends CustomerOrderCommand {
    private final String orderId;
    private final String dishId;
    private final String dishName;
    private final double price;
    private final int quantity;

    public AddDishCommand(String orderId, String dishId, String dishName, double price, int quantity) {
        this.orderId = orderId;
        this.dishId = dishId;
        this.dishName = dishName;
        this.price = price;
        this.quantity = quantity;
    }

    public String getOrderId() { return orderId; }
    public String getDishId() { return dishId; }
    public String getDishName() { return dishName; }
    public double getPrice() { return price; }
    public int getQuantity() { return quantity; }
}