package org.food.cqrs;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

// Сервис запросов
public class CustomerOrderQueryService {
    private final CustomerOrderQueryRepository queryRepository;
    private final Map<String, String> restaurantNames;

    public CustomerOrderQueryService(CustomerOrderQueryRepository queryRepository) {
        this.queryRepository = queryRepository;
        this.restaurantNames = Map.of(
                "R001", "FastFood Москва Центр",
                "R002", "FastFood СПб Невский",
                "R003", "FastFood Екатеринбург",
                "R004", "FastFood Казань"
        );
    }

    public OrderView getOrderById(String orderId) {
        return queryRepository.findById(orderId);
    }

    public List<OrderView> getAllOrders() {
        return queryRepository.findAll();
    }

    public List<OrderView> getOrdersByRestaurant(String restaurantId) {
        return queryRepository.findByRestaurantId(restaurantId);
    }

    public List<OrderView> getOrdersByStatus(String status) {
        return queryRepository.findByStatus(status);
    }

    public List<OrderView> getOrdersByCustomer(String customerId) {
        return queryRepository.findByCustomerId(customerId);
    }

    public OrderStatistics getStatistics() {
        List<OrderView> allOrders = queryRepository.findAll();

        long totalOrders = allOrders.size();
        double totalRevenue = allOrders.stream()
                .mapToDouble(OrderView::getTotalAmount)
                .sum();

        long preparingOrders = allOrders.stream()
                .filter(order -> "PREPARING".equals(order.getStatus()))
                .count();

        long completedToday = allOrders.stream()
                .filter(order -> "COMPLETED".equals(order.getStatus()) &&
                        order.getCreatedAt().toLocalDate().equals(LocalDateTime.now().toLocalDate()))
                .count();

        Map<String, Long> ordersByStatus = allOrders.stream()
                .collect(Collectors.groupingBy(OrderView::getStatus, Collectors.counting()));

        return new OrderStatistics(totalOrders, totalRevenue, preparingOrders,
                completedToday, ordersByStatus);
    }

    public Map<String, Integer> getPopularDishes(int limit) {
        return queryRepository.findAll().stream()
                .flatMap(order -> order.getItems().stream())
                .collect(Collectors.groupingBy(
                        OrderItemView::getDishName,
                        Collectors.summingInt(OrderItemView::getQuantity)
                ))
                .entrySet().stream()
                .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                .limit(limit)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue
                ));
    }

    public static class OrderStatistics {
        private final long totalOrders;
        private final double totalRevenue;
        private final long preparingOrders;
        private final long completedToday;
        private final Map<String, Long> ordersByStatus;

        public OrderStatistics(long totalOrders, double totalRevenue, long preparingOrders,
                               long completedToday, Map<String, Long> ordersByStatus) {
            this.totalOrders = totalOrders;
            this.totalRevenue = totalRevenue;
            this.preparingOrders = preparingOrders;
            this.completedToday = completedToday;
            this.ordersByStatus = ordersByStatus;
        }

        public long getTotalOrders() { return totalOrders; }
        public double getTotalRevenue() { return totalRevenue; }
        public long getPreparingOrders() { return preparingOrders; }
        public long getCompletedToday() { return completedToday; }
        public Map<String, Long> getOrdersByStatus() { return ordersByStatus; }
    }
}