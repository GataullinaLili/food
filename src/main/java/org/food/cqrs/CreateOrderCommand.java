package org.food.cqrs;
// Конкретные команды
class CreateOrderCommand extends CustomerOrderCommand {
    private final String restaurantId;
    private final String customerId;

    public CreateOrderCommand(String restaurantId, String customerId) {
        this.restaurantId = restaurantId;
        this.customerId = customerId;
    }

    public String getRestaurantId() { return restaurantId; }
    public String getCustomerId() { return customerId; }
}