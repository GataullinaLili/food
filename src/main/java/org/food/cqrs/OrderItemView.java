package org.food.cqrs;

class OrderItemView {
    private final String dishId;
    private final String dishName;
    private final double price;
    private int quantity;
    private boolean prepared;

    public OrderItemView(String dishId, String dishName, double price, int quantity) {
        this.dishId = dishId;
        this.dishName = dishName;
        this.price = price;
        this.quantity = quantity;
        this.prepared = false;
    }

    public String getDishId() { return dishId; }
    public String getDishName() { return dishName; }
    public double getPrice() { return price; }
    public int getQuantity() { return quantity; }
    public boolean isPrepared() { return prepared; }
    public double getSubtotal() { return price * quantity; }

    public void setQuantity(int quantity) { this.quantity = quantity; }
    public void setPrepared(boolean prepared) { this.prepared = prepared; }
}