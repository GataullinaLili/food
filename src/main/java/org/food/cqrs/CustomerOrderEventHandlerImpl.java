package org.food.cqrs;
// Обработчик событий для синхронизации
class CustomerOrderEventHandlerImpl implements CustomerOrderEventHandler {
    private final CustomerOrderQueryRepository queryRepository;

    public CustomerOrderEventHandlerImpl(CustomerOrderQueryRepository queryRepository) {
        this.queryRepository = queryRepository;
    }

    @Override
    public void handle(CustomerOrderEvent event) {
        if (event instanceof OrderCreatedEvent) {
            handleOrderCreated((OrderCreatedEvent) event);
        } else if (event instanceof DishAddedEvent) {
            handleDishAdded((DishAddedEvent) event);
        } else if (event instanceof DishQuantityUpdatedEvent) {
            handleDishQuantityUpdated((DishQuantityUpdatedEvent) event);
        } else if (event instanceof OrderStatusChangedEvent) {
            handleOrderStatusChanged((OrderStatusChangedEvent) event);
        } else if (event instanceof DishPreparedEvent) {
            handleDishPrepared((DishPreparedEvent) event);
        }
    }

    private void handleOrderCreated(OrderCreatedEvent event) {
        OrderView orderView = new OrderView(
                event.getOrderId(),
                event.getRestaurantId(),
                event.getCustomerId(),
                event.getCreatedAt(),
                "CREATED",
                0.0
        );
        queryRepository.save(orderView);
        System.out.println("[QUERY] Модель запросов обновлена для нового заказа: #" + event.getOrderId());
    }

    private void handleDishAdded(DishAddedEvent event) {
        OrderView orderView = queryRepository.findById(event.getOrderId());
        if (orderView != null) {
            OrderItemView item = new OrderItemView(
                    event.getDishId(),
                    event.getDishName(),
                    event.getPrice(),
                    event.getQuantity()
            );
            orderView.addItem(item);
            queryRepository.save(orderView);
        }
    }

    private void handleDishQuantityUpdated(DishQuantityUpdatedEvent event) {
        OrderView orderView = queryRepository.findById(event.getOrderId());
        if (orderView != null) {
            orderView.updateItemQuantity(event.getDishId(), event.getNewQuantity());
            queryRepository.save(orderView);
        }
    }

    private void handleOrderStatusChanged(OrderStatusChangedEvent event) {
        OrderView orderView = queryRepository.findById(event.getOrderId());
        if (orderView != null) {
            orderView.updateStatus(event.getNewStatus());
            queryRepository.save(orderView);
            System.out.println("[QUERY] Статус заказа обновлен: #" + event.getOrderId() +
                    " -> " + event.getNewStatus());
        }
    }

    private void handleDishPrepared(DishPreparedEvent event) {
        OrderView orderView = queryRepository.findById(event.getOrderId());
        if (orderView != null) {
            orderView.markItemPrepared(event.getDishId());
            queryRepository.save(orderView);
        }
    }
}