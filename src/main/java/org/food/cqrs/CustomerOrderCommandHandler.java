package org.food.cqrs;

import java.time.LocalDateTime;
import java.util.UUID;

// Обработчик всех команд
public class CustomerOrderCommandHandler {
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

        System.out.println("[COMMAND] Создан заказ #" + orderId + " для клиента " + command.getCustomerId());
    }

    public void handle(AddDishCommand command) {
        CustomerOrderAggregate order = commandRepository.findById(command.getOrderId());
        if (order == null) {
            throw new IllegalArgumentException("Заказ не найден: " + command.getOrderId());
        }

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

        System.out.println("[COMMAND] Добавлено блюдо в заказ #" + command.getOrderId() +
                ": " + command.getDishName() + " x" + command.getQuantity());
    }

    public void handle(UpdateDishQuantityCommand command) {
        CustomerOrderAggregate order = commandRepository.findById(command.getOrderId());
        if (order == null) {
            throw new IllegalArgumentException("Заказ не найден: " + command.getOrderId());
        }

        order.updateDishQuantity(command.getDishId(), command.getNewQuantity());
        commandRepository.save(order);

        eventBus.publish(new DishQuantityUpdatedEvent(
                command.getOrderId(),
                command.getDishId(),
                command.getNewQuantity()
        ));
    }

    public void handle(StartPreparationCommand command) {
        CustomerOrderAggregate order = commandRepository.findById(command.getOrderId());
        if (order == null) {
            throw new IllegalArgumentException("Заказ не найден: " + command.getOrderId());
        }

        order.startPreparation();
        commandRepository.save(order);

        eventBus.publish(new OrderStatusChangedEvent(
                command.getOrderId(),
                "CREATED",
                "PREPARING"
        ));

        System.out.println("[COMMAND] Заказ #" + command.getOrderId() + " начал готовиться");
    }

    public void handle(MarkDishPreparedCommand command) {
        CustomerOrderAggregate order = commandRepository.findById(command.getOrderId());
        if (order == null) {
            throw new IllegalArgumentException("Заказ не найден: " + command.getOrderId());
        }

        order.markDishPrepared(command.getDishId());
        commandRepository.save(order);

        eventBus.publish(new DishPreparedEvent(
                command.getOrderId(),
                command.getDishId()
        ));

        System.out.println("[COMMAND] Блюдо приготовлено в заказе #" + command.getOrderId());
    }

    public void handle(CompleteOrderCommand command) {
        CustomerOrderAggregate order = commandRepository.findById(command.getOrderId());
        if (order == null) {
            throw new IllegalArgumentException("Заказ не найден: " + command.getOrderId());
        }

        order.completeOrder();
        commandRepository.save(order);

        eventBus.publish(new OrderStatusChangedEvent(
                command.getOrderId(),
                order.getStatus(),
                "COMPLETED"
        ));

        System.out.println("[COMMAND] Заказ #" + command.getOrderId() + " завершен");
    }

    public void handle(CancelOrderCommand command) {
        CustomerOrderAggregate order = commandRepository.findById(command.getOrderId());
        if (order == null) {
            throw new IllegalArgumentException("Заказ не найден: " + command.getOrderId());
        }

        order.cancelOrder();
        commandRepository.save(order);

        eventBus.publish(new OrderStatusChangedEvent(
                command.getOrderId(),
                order.getStatus(),
                "CANCELLED"
        ));

        System.out.println("[COMMAND] Заказ #" + command.getOrderId() + " отменен");
    }
}