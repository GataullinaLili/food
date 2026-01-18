package org.food.domain.repositories;

import org.food.domain.entities.*;
import java.util.*;

public interface RestaurantRepository {
    Restaurant findById(String id);
    List<Restaurant> findAll();
    List<Restaurant> findByCity(String city);
    void save(Restaurant restaurant);
}
