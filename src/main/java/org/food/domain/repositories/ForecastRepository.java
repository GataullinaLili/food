package org.food.domain.repositories;

import org.food.domain.aggregates.*;

import java.time.LocalDate;
import java.util.*;

public interface ForecastRepository {
    Forecast findById(String id);
    List<Forecast> findByRestaurantIdAndDate(String restaurantId, LocalDate date);
    void save(Forecast forecast);
}