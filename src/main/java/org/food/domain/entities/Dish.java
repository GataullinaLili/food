package org.food.domain.entities;

import org.food.domain.valueobjects.*;
import java.util.*;

public class Dish extends BaseEntity {
    private String name;
    private String description;
    private double price;
    private boolean isAvailable;
    private final Map<String, Quantity> ingredients; // productId -> quantity

    public Dish(String id, String name, String description, double price) {
        super(id);
        this.name = name;
        this.description = description;
        this.price = price;
        this.isAvailable = true;
        this.ingredients = new HashMap<>();
    }

    public String getName() { return name; }
    public String getDescription() { return description; }
    public double getPrice() { return price; }
    public boolean isAvailable() { return isAvailable; }
    public Map<String, Quantity> getIngredients() { return new HashMap<>(ingredients); }

    public void addIngredient(String productId, Quantity quantity) {
        ingredients.put(productId, quantity);
        updateTimestamp();
    }

    public void removeIngredient(String productId) {
        ingredients.remove(productId);
        updateTimestamp();
    }

    public void setAvailability(boolean available) {
        this.isAvailable = available;
        updateTimestamp();
    }

    public double calculateCost(Map<String, Double> productPrices) {
        return ingredients.entrySet().stream()
                .mapToDouble(entry -> {
                    double productPrice = productPrices.getOrDefault(entry.getKey(), 0.0);
                    return productPrice * entry.getValue().getValue();
                })
                .sum();
    }
}