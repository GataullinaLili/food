package org.food;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.time.LocalDateTime;

// Собираем все CQRS классы в одном месте
public class AllCQRSClasses {

    // ========== CQRS Классы ==========

    // Базовый класс команд
    abstract static class CustomerOrderCommand {
        private final String commandId;
        private final LocalDateTime timestamp;

        protected CustomerOrderCommand() {
            this.commandId = UUID.randomUUID().toString();
            this.timestamp = LocalDateTime.now();
        }

        public String getCommandId() { return commandId; }
        public LocalDateTime getTimestamp() { return timestamp; }
    }

    // Конкретные команды
    static class CreateOrderCommand extends CustomerOrderCommand {
        private final String restaurantId;
        private final String customerId;

        public CreateOrderCommand(String restaurantId, String customerId) {
            this.restaurantId = restaurantId;
            this.customerId = customerId;
        }

        public String getRestaurantId() { return restaurantId; }
        public String getCustomerId() { return customerId; }
    }

    static class AddDishCommand extends CustomerOrderCommand {
        private final String orderId;
        private final String dishId;
        private final String dishName;
        private final double price;
        private final int quantity;

        public AddDishCommand(String orderId, String dishId, String dishName, double price, int quantity) {
            this.orderId = orderId;
            this.dishId = dishId;
            this.dishName = dishName;
            this.price = price;
            this.quantity = quantity;
        }

        public String getOrderId() { return orderId; }
        public String getDishId() { return dishId; }
        public String getDishName() { return dishName; }
        public double getPrice() { return price; }
        public int getQuantity() { return quantity; }
    }

    static class StartPreparationCommand extends CustomerOrderCommand {
        private final String orderId;

        public StartPreparationCommand(String orderId) {
            this.orderId = orderId;
        }

        public String getOrderId() { return orderId; }
    }

    static class CompleteOrderCommand extends CustomerOrderCommand {
        private final String orderId;

        public CompleteOrderCommand(String orderId) {
            this.orderId = orderId;
        }

        public String getOrderId() { return orderId; }
    }

    static class CancelOrderCommand extends CustomerOrderCommand {
        private final String orderId;

        public CancelOrderCommand(String orderId) {
            this.orderId = orderId;
        }

        public String getOrderId() { return orderId; }
    }

    static class UpdateDishQuantityCommand extends CustomerOrderCommand {
        private final String orderId;
        private final String dishId;
        private final int newQuantity;

        public UpdateDishQuantityCommand(String orderId, String dishId, int newQuantity) {
            this.orderId = orderId;
            this.dishId = dishId;
            this.newQuantity = newQuantity;
        }

        public String getOrderId() { return orderId; }
        public String getDishId() { return dishId; }
        public int getNewQuantity() { return newQuantity; }
    }

    static class MarkDishPreparedCommand extends CustomerOrderCommand {
        private final String orderId;
        private final String dishId;

        public MarkDishPreparedCommand(String orderId, String dishId) {
            this.orderId = orderId;
            this.dishId = dishId;
        }

        public String getOrderId() { return orderId; }
        public String getDishId() { return dishId; }
    }

    // Агрегат
    static class CustomerOrderAggregate {
        private final String id;
        private final String restaurantId;
        private final String customerId;
        private final LocalDateTime createdAt;
        private String status; // CREATED, PREPARING, READY, COMPLETED, CANCELLED
        private final Map<String, OrderItem> items;
        private double totalAmount;
        private LocalDateTime updatedAt;

        public static class OrderItem {
            private final String dishId;
            private final String dishName;
            private final double price;
            private int quantity;
            private boolean prepared;

            public OrderItem(String dishId, String dishName, double price, int quantity) {
                this.dishId = dishId;
                this.dishName = dishName;
                this.price = price;
                this.quantity = quantity;
                this.prepared = false;
            }

            public String getDishId() { return dishId; }
            public String getDishName() { return dishName; }
            public double getPrice() { return price; }
            public int getQuantity() { return quantity; }
            public boolean isPrepared() { return prepared; }
            public double getSubtotal() { return price * quantity; }

            public void updateQuantity(int newQuantity) {
                if (newQuantity < 0) {
                    throw new IllegalArgumentException("Количество не может быть отрицательным");
                }
                this.quantity = newQuantity;
            }

            public void markPrepared() {
                this.prepared = true;
            }
        }

        public CustomerOrderAggregate(String id, String restaurantId, String customerId) {
            this.id = id;
            this.restaurantId = restaurantId;
            this.customerId = customerId;
            this.createdAt = LocalDateTime.now();
            this.status = "CREATED";
            this.items = new HashMap<>();
            this.totalAmount = 0.0;
            this.updatedAt = LocalDateTime.now();
        }

        // Команды и бизнес-правила
        public void addDish(String dishId, String dishName, double price, int quantity) {
            if (!"CREATED".equals(status)) {
                throw new IllegalStateException("Нельзя добавлять блюда в заказ со статусом: " + status);
            }

            if (quantity <= 0) {
                throw new IllegalArgumentException("Количество должно быть положительным");
            }

            if (items.containsKey(dishId)) {
                OrderItem existing = items.get(dishId);
                existing.updateQuantity(existing.getQuantity() + quantity);
            } else {
                items.put(dishId, new OrderItem(dishId, dishName, price, quantity));
            }

            recalculateTotal();
            updatedAt = LocalDateTime.now();
        }

        public void updateDishQuantity(String dishId, int newQuantity) {
            if (!items.containsKey(dishId)) {
                throw new IllegalArgumentException("Блюдо не найдено в заказе");
            }

            if (newQuantity <= 0) {
                items.remove(dishId);
            } else {
                items.get(dishId).updateQuantity(newQuantity);
            }

            recalculateTotal();
            updatedAt = LocalDateTime.now();
        }

        public void startPreparation() {
            if (!"CREATED".equals(status)) {
                throw new IllegalStateException("Заказ можно начать готовить только из статуса CREATED");
            }
            this.status = "PREPARING";
            updatedAt = LocalDateTime.now();
        }

        public void markDishPrepared(String dishId) {
            if (!"PREPARING".equals(status)) {
                throw new IllegalStateException("Можно отмечать готовность только в статусе PREPARING");
            }

            if (!items.containsKey(dishId)) {
                throw new IllegalArgumentException("Блюдо не найдено в заказе");
            }

            items.get(dishId).markPrepared();

            // Если все блюда готовы, автоматически переводим в READY
            boolean allPrepared = items.values().stream().allMatch(OrderItem::isPrepared);
            if (allPrepared) {
                this.status = "READY";
            }

            updatedAt = LocalDateTime.now();
        }

        public void completeOrder() {
            if (!"READY".equals(status)) {
                throw new IllegalStateException("Заказ можно завершить только в статусе READY");
            }
            this.status = "COMPLETED";
            updatedAt = LocalDateTime.now();
        }

        public void cancelOrder() {
            if ("COMPLETED".equals(status) || "CANCELLED".equals(status)) {
                throw new IllegalStateException("Нельзя отменить завершенный или отмененный заказ");
            }
            this.status = "CANCELLED";
            updatedAt = LocalDateTime.now();
        }

        private void recalculateTotal() {
            this.totalAmount = items.values().stream()
                    .mapToDouble(OrderItem::getSubtotal)
                    .sum();
        }

        // Геттеры
        public String getId() { return id; }
        public String getRestaurantId() { return restaurantId; }
        public String getCustomerId() { return customerId; }
        public LocalDateTime getCreatedAt() { return createdAt; }
        public String getStatus() { return status; }
        public Map<String, OrderItem> getItems() { return new HashMap<>(items); }
        public double getTotalAmount() { return totalAmount; }
        public LocalDateTime getUpdatedAt() { return updatedAt; }

        public int getTotalItems() {
            return items.values().stream().mapToInt(OrderItem::getQuantity).sum();
        }
    }

    // Репозитории команд
    interface CustomerOrderCommandRepository {
        void save(CustomerOrderAggregate order);
        CustomerOrderAggregate findById(String orderId);
        List<CustomerOrderAggregate> findAll();
        List<CustomerOrderAggregate> findByStatus(String status);
    }

    static class InMemoryCustomerOrderCommandRepository implements CustomerOrderCommandRepository {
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
        public List<CustomerOrderAggregate> findByStatus(String status) {
            return orders.values().stream()
                    .filter(order -> order.getStatus().equals(status))
                    .toList();
        }
    }

    // События
    abstract static class CustomerOrderEvent {
        private final String eventId;
        private final LocalDateTime timestamp;

        protected CustomerOrderEvent() {
            this.eventId = UUID.randomUUID().toString();
            this.timestamp = LocalDateTime.now();
        }

        public String getEventId() { return eventId; }
        public LocalDateTime getTimestamp() { return timestamp; }
    }

    static class OrderCreatedEvent extends CustomerOrderEvent {
        private final String orderId;
        private final String restaurantId;
        private final String customerId;
        private final LocalDateTime createdAt;

        public OrderCreatedEvent(String orderId, String restaurantId, String customerId, LocalDateTime createdAt) {
            this.orderId = orderId;
            this.restaurantId = restaurantId;
            this.customerId = customerId;
            this.createdAt = createdAt;
        }

        public String getOrderId() { return orderId; }
        public String getRestaurantId() { return restaurantId; }
        public String getCustomerId() { return customerId; }
        public LocalDateTime getCreatedAt() { return createdAt; }
    }

    static class DishAddedEvent extends CustomerOrderEvent {
        private final String orderId;
        private final String dishId;
        private final String dishName;
        private final int quantity;
        private final double price;

        public DishAddedEvent(String orderId, String dishId, String dishName, int quantity, double price) {
            this.orderId = orderId;
            this.dishId = dishId;
            this.dishName = dishName;
            this.quantity = quantity;
            this.price = price;
        }

        public String getOrderId() { return orderId; }
        public String getDishId() { return dishId; }
        public String getDishName() { return dishName; }
        public int getQuantity() { return quantity; }
        public double getPrice() { return price; }
    }

    static class OrderStatusChangedEvent extends CustomerOrderEvent {
        private final String orderId;
        private final String newStatus;

        public OrderStatusChangedEvent(String orderId, String newStatus) {
            this.orderId = orderId;
            this.newStatus = newStatus;
        }

        public String getOrderId() { return orderId; }
        public String getNewStatus() { return newStatus; }
    }

    // EventBus
    interface CustomerOrderEventHandler {
        void handle(CustomerOrderEvent event);
    }

    static class CustomerOrderEventBus {
        private final List<CustomerOrderEventHandler> handlers = new ArrayList<>();

        public void register(CustomerOrderEventHandler handler) {
            handlers.add(handler);
        }

        public void publish(CustomerOrderEvent event) {
            handlers.forEach(handler -> handler.handle(event));
        }
    }

    // Query Side
    static class OrderItemView {
        private final String dishId;
        private final String dishName;
        private final double price;
        private int quantity;

        public OrderItemView(String dishId, String dishName, double price, int quantity) {
            this.dishId = dishId;
            this.dishName = dishName;
            this.price = price;
            this.quantity = quantity;
        }

        public String getDishId() { return dishId; }
        public String getDishName() { return dishName; }
        public double getPrice() { return price; }
        public int getQuantity() { return quantity; }
        public double getSubtotal() { return price * quantity; }

        public void setQuantity(int quantity) { this.quantity = quantity; }
    }

    static class OrderView {
        private final String id;
        private final String restaurantId;
        private final String customerId;
        private final LocalDateTime createdAt;
        private String status;
        private double totalAmount;
        private final List<OrderItemView> items;

        public OrderView(String id, String restaurantId, String customerId) {
            this.id = id;
            this.restaurantId = restaurantId;
            this.customerId = customerId;
            this.createdAt = LocalDateTime.now();
            this.status = "CREATED";
            this.totalAmount = 0.0;
            this.items = new ArrayList<>();
        }

        public String getId() { return id; }
        public String getRestaurantId() { return restaurantId; }
        public String getCustomerId() { return customerId; }
        public LocalDateTime getCreatedAt() { return createdAt; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public double getTotalAmount() {
            // Пересчитываем на лету
            return items.stream().mapToDouble(OrderItemView::getSubtotal).sum();
        }
        public List<OrderItemView> getItems() { return new ArrayList<>(items); }

        public void addItem(OrderItemView item) {
            items.add(item);
        }

        public void updateItemQuantity(String dishId, int quantity) {
            items.stream()
                    .filter(item -> item.getDishId().equals(dishId))
                    .findFirst()
                    .ifPresent(item -> {
                        if (quantity <= 0) {
                            items.remove(item);
                        } else {
                            item.setQuantity(quantity);
                        }
                    });
        }
    }

    interface CustomerOrderQueryRepository {
        void save(OrderView orderView);
        OrderView findById(String orderId);
        List<OrderView> findAll();
        List<OrderView> findByRestaurantId(String restaurantId);
        List<OrderView> findByStatus(String status);
        List<OrderView> findByCustomerId(String customerId);
    }

    static class InMemoryCustomerOrderQueryRepository implements CustomerOrderQueryRepository {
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

    // Event Handler
    static class CustomerOrderEventHandlerImpl implements CustomerOrderEventHandler {
        private final CustomerOrderQueryRepository queryRepository;

        public CustomerOrderEventHandlerImpl(CustomerOrderQueryRepository queryRepository) {
            this.queryRepository = queryRepository;
        }

        @Override
        public void handle(CustomerOrderEvent event) {
            if (event instanceof OrderCreatedEvent) {
                OrderCreatedEvent e = (OrderCreatedEvent) event;
                OrderView orderView = new OrderView(e.getOrderId(), e.getRestaurantId(), e.getCustomerId());
                queryRepository.save(orderView);
            } else if (event instanceof DishAddedEvent) {
                DishAddedEvent e = (DishAddedEvent) event;
                OrderView orderView = queryRepository.findById(e.getOrderId());
                if (orderView != null) {
                    orderView.addItem(new OrderItemView(e.getDishId(), e.getDishName(), e.getPrice(), e.getQuantity()));
                    queryRepository.save(orderView);
                }
            } else if (event instanceof OrderStatusChangedEvent) {
                OrderStatusChangedEvent e = (OrderStatusChangedEvent) event;
                OrderView orderView = queryRepository.findById(e.getOrderId());
                if (orderView != null) {
                    orderView.setStatus(e.getNewStatus());
                    queryRepository.save(orderView);
                }
            }
        }
    }

    // Command Handler
    static class CustomerOrderCommandHandler {
        private final CustomerOrderCommandRepository commandRepository;
        private final CustomerOrderEventBus eventBus;

        public CustomerOrderCommandHandler(CustomerOrderCommandRepository commandRepository,
                                           CustomerOrderEventBus eventBus) {
            this.commandRepository = commandRepository;
            this.eventBus = eventBus;
        }

        public void handle(CreateOrderCommand command) {
            String orderId = "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            CustomerOrderAggregate order = new CustomerOrderAggregate(
                    orderId,
                    command.getRestaurantId(),
                    command.getCustomerId()
            );

            commandRepository.save(order);
            eventBus.publish(new OrderCreatedEvent(
                    orderId,
                    command.getRestaurantId(),
                    command.getCustomerId(),
                    LocalDateTime.now()
            ));
        }

        public void handle(AddDishCommand command) {
            CustomerOrderAggregate order = commandRepository.findById(command.getOrderId());
            if (order != null) {
                order.addDish(
                        command.getDishId(),
                        command.getDishName(),
                        command.getPrice(),
                        command.getQuantity()
                );
                commandRepository.save(order);
                eventBus.publish(new DishAddedEvent(
                        command.getOrderId(),
                        command.getDishId(),
                        command.getDishName(),
                        command.getQuantity(),
                        command.getPrice()
                ));
            }
        }

        public void handle(StartPreparationCommand command) {
            CustomerOrderAggregate order = commandRepository.findById(command.getOrderId());
            if (order != null) {
                order.startPreparation();
                commandRepository.save(order);
                eventBus.publish(new OrderStatusChangedEvent(command.getOrderId(), "PREPARING"));
            }
        }

        public void handle(CompleteOrderCommand command) {
            CustomerOrderAggregate order = commandRepository.findById(command.getOrderId());
            if (order != null) {
                order.completeOrder();
                commandRepository.save(order);
                eventBus.publish(new OrderStatusChangedEvent(command.getOrderId(), "COMPLETED"));
            }
        }
    }

    // Query Service
    static class CustomerOrderQueryService {
        private final CustomerOrderQueryRepository queryRepository;

        public CustomerOrderQueryService(CustomerOrderQueryRepository queryRepository) {
            this.queryRepository = queryRepository;
        }

        public List<OrderView> getAllOrders() {
            return queryRepository.findAll();
        }
    }

    // Генератор ID
    static class CustomerIdGenerator {
        private static int counter = 1000;

        public static String generateCustomerId() {
            return "CUST" + (counter++);
        }
    }
}
