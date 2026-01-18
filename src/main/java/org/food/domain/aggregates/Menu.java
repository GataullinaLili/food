package org.food.domain.aggregates;

import org.food.domain.entities.*;
import java.time.LocalDateTime;
import java.util.*;


public class Menu {
    private final Restaurant restaurant;
    private final Set<Dish> dishes;
    private LocalDateTime lastUpdated;

    public Menu(Restaurant restaurant) {
        this.restaurant = restaurant;
        this.dishes = new HashSet<>();
        this.lastUpdated = LocalDateTime.now();
    }

    public void addDish(Dish dish) {
        dishes.add(dish);
        restaurant.addMenuItem(dish.getId());
        lastUpdated = LocalDateTime.now();
    }

    public void removeDish(Dish dish) {
        dishes.remove(dish);
        restaurant.removeMenuItem(dish.getId());
        lastUpdated = LocalDateTime.now();
    }

    public List<Dish> getAvailableDishes() {
        return dishes.stream()
                .filter(Dish::isAvailable)
                .filter(dish -> restaurant.hasSufficientIngredients(dish, 1))
                .toList();
    }

    public boolean canPrepareDish(Dish dish, int quantity) {
        return restaurant.hasSufficientIngredients(dish, quantity);
    }

    public Restaurant getRestaurant() { return restaurant; }
    public Set<Dish> getDishes() { return new HashSet<>(dishes); }
    public LocalDateTime getLastUpdated() { return lastUpdated; }
}

