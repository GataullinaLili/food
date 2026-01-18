package org.food.cqrs;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

class InMemoryCustomerOrderCommandRepository implements CustomerOrderCommandRepository {
    private final Map<String, CustomerOrderAggregate> orders = new ConcurrentHashMap<>();

    @Override
    public void save(CustomerOrderAggregate order) {
        orders.put(order.getId(), order);
    }

    @Override
    public CustomerOrderAggregate findById(String orderId) {
        return orders.get(orderId);
    }

    @Override
    public List<CustomerOrderAggregate> findAll() {
        return new ArrayList<>(orders.values());
    }

    @Override
    public List<CustomerOrderAggregate> findByRestaurantId(String restaurantId) {
        return orders.values().stream()
                .filter(order -> order.getRestaurantId().equals(restaurantId))
                .toList();
    }

    @Override
    public List<CustomerOrderAggregate> findByStatus(String status) {
        return orders.values().stream()
                .filter(order -> order.getStatus().equals(status))
                .toList();
    }
}