package org.food.cqrs;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

interface CustomerOrderQueryRepository {
    void save(OrderView orderView);
    OrderView findById(String orderId);
    List<OrderView> findAll();
    List<OrderView> findByRestaurantId(String restaurantId);
    List<OrderView> findByStatus(String status);
    List<OrderView> findByCustomerId(String customerId);
}
