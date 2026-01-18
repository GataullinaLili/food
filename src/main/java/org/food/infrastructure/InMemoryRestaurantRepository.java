package org.food.infrastructure;

import org.food.domain.repositories.RestaurantRepository;
import org.food.domain.entities.Restaurant;
import java.util.*;

public class InMemoryRestaurantRepository implements RestaurantRepository {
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
                .filter(restaurant -> restaurant.getCity().equalsIgnoreCase(city))
                .toList();
    }

    @Override
    public void save(Restaurant restaurant) {
        restaurants.put(restaurant.getId(), restaurant);
    }

    // Метод для инициализации тестовыми данными
    public void initializeWithTestData(List<Restaurant> testRestaurants) {
        testRestaurants.forEach(this::save);
    }
}