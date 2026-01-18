package org.food.infrastructure;

import org.food.domain.entities.*;
import org.food.domain.repositories.*;
import java.util.*;

public class InMemoryInventoryRepository implements RestaurantRepository {
    private final Map<String, Restaurant> restaurants = new HashMap<>();

    @Override
    public Restaurant findById(String id) {
        return restaurants.get(id);
    }

    @Override
    public List<Restaurant> findAll() {
        return new ArrayList<>(restaurants.values());
    }

    @Override
    public List<Restaurant> findByCity(String city) {
        return restaurants.values().stream()
                .filter(r -> r.getCity().equalsIgnoreCase(city))
                .toList();
    }

    @Override
    public void save(Restaurant restaurant) {
        restaurants.put(restaurant.getId(), restaurant);
    }

    public void clear() {
        restaurants.clear();
    }
}
