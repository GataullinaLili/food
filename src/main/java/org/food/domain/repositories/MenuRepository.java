package org.food.domain.repositories;

import org.food.domain.aggregates.*;

public interface MenuRepository {
    Menu findByRestaurantId(String restaurantId);
    void save(Menu menu);
}