package org.food.cqrs;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

interface CustomerOrderCommandRepository {
    void save(CustomerOrderAggregate order);
    CustomerOrderAggregate findById(String orderId);
    List<CustomerOrderAggregate> findAll();
    List<CustomerOrderAggregate> findByRestaurantId(String restaurantId);
    List<CustomerOrderAggregate> findByStatus(String status);
}

