package org.food.cqrs;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


class InMemoryCustomerOrderQueryRepository implements CustomerOrderQueryRepository {
    private final Map<String, OrderView> orders = new ConcurrentHashMap<>();

    @Override
    public void save(OrderView orderView) {
        orders.put(orderView.getId(), orderView);
    }

    @Override
    public OrderView findById(String orderId) {
        return orders.get(orderId);
    }

    @Override
    public List<OrderView> findAll() {
        return new ArrayList<>(orders.values());
    }

    @Override
    public List<OrderView> findByRestaurantId(String restaurantId) {
        return orders.values().stream()
                .filter(order -> order.getRestaurantId().equals(restaurantId))
                .toList();
    }

    @Override
    public List<OrderView> findByStatus(String status) {
        return orders.values().stream()
                .filter(order -> order.getStatus().equals(status))
                .toList();
    }

    @Override
    public List<OrderView> findByCustomerId(String customerId) {
        return orders.values().stream()
                .filter(order -> order.getCustomerId().equals(customerId))
                .toList();
    }
}