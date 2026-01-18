package org.food.domain.events;

public class StockLevelCriticalEvent extends DomainEvent {
    private final String productId;
    private final String restaurantId;
    private final int currentLevel;
    private final int criticalLevel;

    public StockLevelCriticalEvent(String productId, String restaurantId,
                                   int currentLevel, int criticalLevel) {
        this.productId = productId;
        this.restaurantId = restaurantId;
        this.currentLevel = currentLevel;
        this.criticalLevel = criticalLevel;
    }

    public String getProductId() { return productId; }
    public String getRestaurantId() { return restaurantId; }
    public int getCurrentLevel() { return currentLevel; }
    public int getCriticalLevel() { return criticalLevel; }
}
