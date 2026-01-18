package org.food.cqrs;

import org.food.TestDataInitializer;
import org.food.domain.entities.Dish;
import org.food.domain.entities.Restaurant;

import java.util.*;

public class CQRSOrdersDemo {

    public static void runDemo(TestDataInitializer initializer) {
        System.out.println("Демонстрация CQRS для клиентских заказов");
        System.out.println("Полное разделение на командную и запросную стороны");

        // Инициализация компонентов CQRS
        InMemoryCustomerOrderCommandRepository commandRepo = new InMemoryCustomerOrderCommandRepository();
        InMemoryCustomerOrderQueryRepository queryRepo = new InMemoryCustomerOrderQueryRepository();

        CustomerOrderEventBus eventBus = new CustomerOrderEventBus();
        CustomerOrderEventHandlerImpl eventHandler = new CustomerOrderEventHandlerImpl(queryRepo);
        eventBus.register(eventHandler);

        CustomerOrderCommandHandler commandHandler = new CustomerOrderCommandHandler(commandRepo, eventBus);
        CustomerOrderQueryService queryService = new CustomerOrderQueryService(queryRepo);

        System.out.println("\n1. Создание нескольких заказов:");

        // Автоматическая генерация ID клиентов
        String customer1 = CustomerIdGenerator.generateCustomerId();
        String customer2 = CustomerIdGenerator.generateCustomerId();
        String customer3 = CustomerIdGenerator.generateAnonymousCustomerId();

        // Создаем заказы
        commandHandler.handle(new CreateOrderCommand("R001", customer1));
        commandHandler.handle(new CreateOrderCommand("R002", customer2));
        commandHandler.handle(new CreateOrderCommand("R001", customer3));

        // Получаем ID созданных заказов
        List<CustomerOrderAggregate> allOrders = commandRepo.findAll();
        String order1Id = allOrders.get(0).getId();
        String order2Id = allOrders.get(1).getId();
        String order3Id = allOrders.get(2).getId();

        // Добавляем блюда в заказы
        List<Dish> dishes = initializer.getDishes();

        // В заказ 1
        commandHandler.handle(new AddDishCommand(order1Id, "D001", "Классический бургер", 299.0, 2));
        commandHandler.handle(new AddDishCommand(order1Id, "D003", "Картофель фри", 99.0, 1));
        commandHandler.handle(new AddDishCommand(order1Id, "D004", "Кока-кола 0.5л", 89.0, 2));

        // В заказ 2
        commandHandler.handle(new AddDishCommand(order2Id, "D002", "Чикенбургер", 249.0, 3));
        commandHandler.handle(new AddDishCommand(order2Id, "D005", "Комбо-обед", 399.0, 1));

        // В заказ 3
        commandHandler.handle(new AddDishCommand(order3Id, "D001", "Классический бургер", 299.0, 1));
        commandHandler.handle(new AddDishCommand(order3Id, "D004", "Кока-кола 0.5л", 89.0, 1));

        System.out.println("\n2. Тестирование изменения состава заказа:");
        commandHandler.handle(new UpdateDishQuantityCommand(order1Id, "D001", 3)); // Изменяем количество
        commandHandler.handle(new UpdateDishQuantityCommand(order1Id, "D004", 0)); // Удаляем

        System.out.println("\n3. Отслеживание статуса приготовления:");
        commandHandler.handle(new StartPreparationCommand(order1Id));
        commandHandler.handle(new MarkDishPreparedCommand(order1Id, "D001"));
        commandHandler.handle(new MarkDishPreparedCommand(order1Id, "D003"));
        commandHandler.handle(new CompleteOrderCommand(order1Id));

        System.out.println("\n4. Генерация различных представлений данных:");

        // Статистика
        CustomerOrderQueryService.OrderStatistics stats = queryService.getStatistics();
        System.out.println("\nОбщая статистика:");
        System.out.println("Всего заказов: " + stats.getTotalOrders());
        System.out.println("Общая выручка: " + String.format("%.2f", stats.getTotalRevenue()) + " руб.");
        System.out.println("Готовятся сейчас: " + stats.getPreparingOrders());
        System.out.println("Завершено сегодня: " + stats.getCompletedToday());

        System.out.println("\nРаспределение по статусам:");
        stats.getOrdersByStatus().forEach((status, count) -> {
            System.out.println("  " + status + ": " + count + " заказов");
        });

        // Популярные блюда
        System.out.println("\nПопулярные блюда:");
        queryService.getPopularDishes(3).forEach((dish, count) -> {
            System.out.println("  " + dish + ": " + count + " порций");
        });

        System.out.println("\nДемонстрация завершена успешно!");
    }

    public static void runInteractiveDemo(TestDataInitializer initializer) {
        Scanner scanner = new Scanner(System.in);

        // Инициализация CQRS
        InMemoryCustomerOrderCommandRepository commandRepo = new InMemoryCustomerOrderCommandRepository();
        InMemoryCustomerOrderQueryRepository queryRepo = new InMemoryCustomerOrderQueryRepository();

        CustomerOrderEventBus eventBus = new CustomerOrderEventBus();
        CustomerOrderEventHandlerImpl eventHandler = new CustomerOrderEventHandlerImpl(queryRepo);
        eventBus.register(eventHandler);

        CustomerOrderCommandHandler commandHandler = new CustomerOrderCommandHandler(commandRepo, eventBus);
        CustomerOrderQueryService queryService = new CustomerOrderQueryService(queryRepo);

        // Справочник ресторанов
        Map<String, String> restaurants = Map.of(
                "R001", "FastFood Москва Центр",
                "R002", "FastFood СПб Невский",
                "R003", "FastFood Екатеринбург",
                "R004", "FastFood Казань"
        );

        while (true) {
            System.out.println("\n=== CQRS: УПРАВЛЕНИЕ КЛИЕНТСКИМИ ЗАКАЗАМИ ===");
            System.out.println("1. Создать новый заказ");
            System.out.println("2. Добавить блюда в заказ");
            System.out.println("3. Изменить состав заказа");
            System.out.println("4. Начать приготовление заказа");
            System.out.println("5. Отметить блюдо готовым");
            System.out.println("6. Завершить заказ");
            System.out.println("7. Отменить заказ");
            System.out.println("8. Просмотреть все заказы");
            System.out.println("9. Статистика заказов");
            System.out.println("10. Популярные блюда");
            System.out.println("0. Назад");
            System.out.print("Выберите опцию: ");

            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1:
                    createNewOrder(commandHandler, scanner, restaurants);
                    break;
                case 2:
                    addDishesToOrder(commandHandler, scanner, initializer, commandRepo);
                    break;
                case 3:
                    updateOrderItems(commandHandler, scanner, commandRepo);
                    break;
                case 4:
                    startOrderPreparation(commandHandler, scanner, commandRepo);
                    break;
                case 5:
                    markDishPrepared(commandHandler, scanner, commandRepo);
                    break;
                case 6:
                    completeOrder(commandHandler, scanner, commandRepo);
                    break;
                case 7:
                    cancelOrder(commandHandler, scanner, commandRepo);
                    break;
                case 8:
                    viewAllOrders(queryService);
                    break;
                case 9:
                    viewStatistics(queryService);
                    break;
                case 10:
                    viewPopularDishes(queryService);
                    break;
                case 0:
                    return;
                default:
                    System.out.println("Неверный выбор!");
            }
        }
    }

    private static void createNewOrder(CustomerOrderCommandHandler handler, Scanner scanner,
                                       Map<String, String> restaurants) {
        System.out.println("\n=== СОЗДАНИЕ НОВОГО ЗАКАЗА ===");

        // Выбор ресторана
        System.out.println("Выберите ресторан:");
        List<String> restaurantIds = new ArrayList<>(restaurants.keySet());
        for (int i = 0; i < restaurantIds.size(); i++) {
            String id = restaurantIds.get(i);
            System.out.printf("%d. %s (ID: %s)%n", (i + 1), restaurants.get(id), id);
        }

        System.out.print("\nВыберите номер ресторана (1-" + restaurantIds.size() + "): ");
        int restaurantChoice = scanner.nextInt();
        scanner.nextLine();

        if (restaurantChoice < 1 || restaurantChoice > restaurantIds.size()) {
            System.out.println("Неверный выбор!");
            return;
        }

        String restaurantId = restaurantIds.get(restaurantChoice - 1);
        String restaurantName = restaurants.get(restaurantId);

        // Генерация ID клиента
        String customerId = CustomerIdGenerator.generateCustomerId();
        System.out.println("\nСгенерирован ID клиента: " + customerId);
        System.out.println("Ресторан: " + restaurantName);

        System.out.print("\nПодтвердить создание заказа? (да/нет): ");
        String confirm = scanner.nextLine();

        if (confirm.equalsIgnoreCase("да")) {
            try {
                handler.handle(new CreateOrderCommand(restaurantId, customerId));
                System.out.println("✓ Заказ успешно создан!");
                System.out.println("ID клиента: " + customerId);
                System.out.println("Ресторан: " + restaurantName);
            } catch (Exception e) {
                System.out.println("✗ Ошибка при создании заказа: " + e.getMessage());
            }
        } else {
            System.out.println("✗ Создание заказа отменено");
        }
    }

    private static void addDishesToOrder(CustomerOrderCommandHandler handler, Scanner scanner,
                                         TestDataInitializer initializer,
                                         InMemoryCustomerOrderCommandRepository commandRepo) {

        // Показываем список заказов для выбора
        List<CustomerOrderAggregate> allOrders = commandRepo.findAll();

        if (allOrders.isEmpty()) {
            System.out.println("Нет созданных заказов");
            return;
        }

        System.out.println("\n=== ВЫБОР ЗАКАЗА ДЛЯ ДОБАВЛЕНИЯ БЛЮД ===");
        for (int i = 0; i < allOrders.size(); i++) {
            CustomerOrderAggregate order = allOrders.get(i);
            System.out.printf("%d. Заказ #%-10s | Ресторан: %-10s | Клиент: %-10s | Статус: %-12s%n",
                    (i + 1), order.getId(), order.getRestaurantId(),
                    order.getCustomerId(), order.getStatus());
        }

        System.out.print("\nВыберите номер заказа (1-" + allOrders.size() + "): ");
        int orderChoice = scanner.nextInt();
        scanner.nextLine();

        if (orderChoice < 1 || orderChoice > allOrders.size()) {
            System.out.println("Неверный выбор!");
            return;
        }

        CustomerOrderAggregate selectedOrder = allOrders.get(orderChoice - 1);
        String orderId = selectedOrder.getId();

        // Проверяем статус заказа
        if (!"CREATED".equals(selectedOrder.getStatus())) {
            System.out.println("✗ Нельзя добавлять блюда в заказ со статусом: " + selectedOrder.getStatus());
            return;
        }

        System.out.println("\nВыбран заказ: #" + orderId);
        System.out.println("Статус: " + selectedOrder.getStatus());

        // Выбор блюд
        selectAndAddDishes(handler, scanner, initializer, orderId);
    }

    private static void selectAndAddDishes(CustomerOrderCommandHandler handler, Scanner scanner,
                                           TestDataInitializer initializer, String orderId) {
        System.out.println("\n=== ДОСТУПНЫЕ БЛЮДА ===");
        List<Dish> dishes = initializer.getDishes();

        boolean addingMore = true;

        while (addingMore) {
            // Показываем блюда с нумерацией
            for (int i = 0; i < dishes.size(); i++) {
                Dish d = dishes.get(i);
                System.out.printf("%d. %-25s - %6.2f руб. | Ингредиентов: %d%n",
                        (i + 1), d.getName(), d.getPrice(), d.getIngredients().size());
            }

            System.out.print("\nВыберите номер блюда (1-" + dishes.size() + ", 0 для завершения): ");
            int dishChoice = scanner.nextInt();

            if (dishChoice == 0) {
                System.out.println("Завершение добавления блюд");
                return;
            }

            if (dishChoice < 1 || dishChoice > dishes.size()) {
                System.out.println("Неверный выбор!");
                continue;
            }

            Dish selectedDish = dishes.get(dishChoice - 1);

            System.out.print("Введите количество: ");
            int quantity = scanner.nextInt();
            scanner.nextLine();

            if (quantity <= 0) {
                System.out.println("Количество должно быть положительным!");
                continue;
            }

            // Показываем детали блюда
            System.out.println("\n=== ПОДРОБНОСТИ БЛЮДА ===");
            System.out.println("Название: " + selectedDish.getName());
            System.out.println("Описание: " + selectedDish.getDescription());
            System.out.println("Цена: " + selectedDish.getPrice() + " руб.");
            System.out.println("Стоимость " + quantity + " порций: " +
                    (selectedDish.getPrice() * quantity) + " руб.");

            System.out.print("\nПодтвердить добавление " + quantity + " порций '" +
                    selectedDish.getName() + "'? (да/нет): ");
            String confirm = scanner.nextLine();

            if (confirm.equalsIgnoreCase("да")) {
                try {
                    handler.handle(new AddDishCommand(
                            orderId,
                            selectedDish.getId(),
                            selectedDish.getName(),
                            selectedDish.getPrice(),
                            quantity
                    ));
                    System.out.println("✓ Блюда успешно добавлены в заказ!");
                } catch (Exception e) {
                    System.out.println("✗ Ошибка: " + e.getMessage());
                }
            } else {
                System.out.println("✗ Добавление отменено");
            }

            System.out.print("\nДобавить еще блюда в этот заказ? (да/нет): ");
            addingMore = scanner.nextLine().equalsIgnoreCase("да");
        }
    }

    private static void updateOrderItems(CustomerOrderCommandHandler handler, Scanner scanner,
                                         InMemoryCustomerOrderCommandRepository commandRepo) {
        // Показываем список заказов
        List<CustomerOrderAggregate> allOrders = commandRepo.findAll();

        if (allOrders.isEmpty()) {
            System.out.println("Нет созданных заказов");
            return;
        }

        System.out.println("\n=== ВЫБОР ЗАКАЗА ДЛЯ ИЗМЕНЕНИЯ ===");
        for (int i = 0; i < allOrders.size(); i++) {
            CustomerOrderAggregate order = allOrders.get(i);
            System.out.printf("%d. Заказ #%-10s | Блюд: %d | Сумма: %.2f руб.%n",
                    (i + 1), order.getId(), order.getItems().size(), order.getTotalAmount());
        }

        System.out.print("\nВыберите номер заказа (1-" + allOrders.size() + "): ");
        int orderChoice = scanner.nextInt();
        scanner.nextLine();

        if (orderChoice < 1 || orderChoice > allOrders.size()) {
            System.out.println("Неверный выбор!");
            return;
        }

        CustomerOrderAggregate selectedOrder = allOrders.get(orderChoice - 1);
        String orderId = selectedOrder.getId();

        // Показываем текущие блюда в заказе
        System.out.println("\n=== ТЕКУЩИЕ БЛЮДА В ЗАКАЗЕ ===");
        Map<String, CustomerOrderAggregate.OrderItem> items = selectedOrder.getItems();

        if (items.isEmpty()) {
            System.out.println("В заказе нет блюд");
            return;
        }

        List<String> dishIds = new ArrayList<>(items.keySet());
        for (int i = 0; i < dishIds.size(); i++) {
            String dishId = dishIds.get(i);
            CustomerOrderAggregate.OrderItem item = items.get(dishId);
            System.out.printf("%d. %-25s x%d - %.2f руб.%n",
                    (i + 1), item.getDishName(), item.getQuantity(), item.getSubtotal());
        }

        System.out.print("\nВыберите номер блюда для изменения (1-" + dishIds.size() + "): ");
        int dishChoice = scanner.nextInt();
        scanner.nextLine();

        if (dishChoice < 1 || dishChoice > dishIds.size()) {
            System.out.println("Неверный выбор!");
            return;
        }

        String selectedDishId = dishIds.get(dishChoice - 1);
        CustomerOrderAggregate.OrderItem selectedItem = items.get(selectedDishId);

        System.out.print("Введите новое количество (текущее: " + selectedItem.getQuantity() +
                ", 0 для удаления): ");
        int newQuantity = scanner.nextInt();
        scanner.nextLine();

        System.out.print("\nПодтвердить изменение? (да/нет): ");
        String confirm = scanner.nextLine();

        if (confirm.equalsIgnoreCase("да")) {
            try {
                handler.handle(new UpdateDishQuantityCommand(orderId, selectedDishId, newQuantity));
                if (newQuantity == 0) {
                    System.out.println("✓ Блюдо удалено из заказа");
                } else {
                    System.out.println("✓ Количество обновлено");
                }
            } catch (Exception e) {
                System.out.println("✗ Ошибка: " + e.getMessage());
            }
        } else {
            System.out.println("✗ Изменение отменено");
        }
    }

    private static void startOrderPreparation(CustomerOrderCommandHandler handler, Scanner scanner,
                                              InMemoryCustomerOrderCommandRepository commandRepo) {
        List<CustomerOrderAggregate> createdOrders = commandRepo.findByStatus("CREATED");

        if (createdOrders.isEmpty()) {
            System.out.println("Нет заказов, ожидающих приготовления");
            return;
        }

        System.out.println("\n=== ВЫБОР ЗАКАЗА ДЛЯ НАЧАЛА ПРИГОТОВЛЕНИЯ ===");
        for (int i = 0; i < createdOrders.size(); i++) {
            CustomerOrderAggregate order = createdOrders.get(i);
            System.out.printf("%d. Заказ #%-10s | Блюд: %d | Сумма: %.2f руб.%n",
                    (i + 1), order.getId(), order.getItems().size(), order.getTotalAmount());
        }

        System.out.print("\nВыберите номер заказа (1-" + createdOrders.size() + "): ");
        int orderChoice = scanner.nextInt();
        scanner.nextLine();

        if (orderChoice < 1 || orderChoice > createdOrders.size()) {
            System.out.println("Неверный выбор!");
            return;
        }

        CustomerOrderAggregate selectedOrder = createdOrders.get(orderChoice - 1);
        String orderId = selectedOrder.getId();

        System.out.print("Подтвердить начало приготовления заказа #" + orderId +
                " (сумма: " + selectedOrder.getTotalAmount() + " руб.)? (да/нет): ");
        String confirm = scanner.nextLine();

        if (confirm.equalsIgnoreCase("да")) {
            try {
                handler.handle(new StartPreparationCommand(orderId));
                System.out.println("✓ Заказ начал готовиться!");
            } catch (Exception e) {
                System.out.println("✗ Ошибка: " + e.getMessage());
            }
        } else {
            System.out.println("✗ Отменено");
        }
    }

    private static void markDishPrepared(CustomerOrderCommandHandler handler, Scanner scanner,
                                         InMemoryCustomerOrderCommandRepository commandRepo) {
        List<CustomerOrderAggregate> preparingOrders = commandRepo.findByStatus("PREPARING");

        if (preparingOrders.isEmpty()) {
            System.out.println("Нет заказов в процессе приготовления");
            return;
        }

        System.out.println("\n=== ВЫБОР ЗАКАЗА ===");
        for (int i = 0; i < preparingOrders.size(); i++) {
            CustomerOrderAggregate order = preparingOrders.get(i);
            System.out.printf("%d. Заказ #%-10s | Блюд: %d | Готово: %d/%d%n",
                    (i + 1), order.getId(), order.getItems().size(),
                    order.getItems().values().stream().filter(item -> item.isPrepared()).count(),
                    order.getItems().size());
        }

        System.out.print("\nВыберите номер заказа (1-" + preparingOrders.size() + "): ");
        int orderChoice = scanner.nextInt();
        scanner.nextLine();

        if (orderChoice < 1 || orderChoice > preparingOrders.size()) {
            System.out.println("Неверный выбор!");
            return;
        }

        CustomerOrderAggregate selectedOrder = preparingOrders.get(orderChoice - 1);
        String orderId = selectedOrder.getId();

        // Показываем блюда в заказе
        System.out.println("\n=== БЛЮДА В ЗАКАЗЕ ===");
        Map<String, CustomerOrderAggregate.OrderItem> items = selectedOrder.getItems();
        List<String> dishIds = new ArrayList<>(items.keySet());

        for (int i = 0; i < dishIds.size(); i++) {
            String dishId = dishIds.get(i);
            CustomerOrderAggregate.OrderItem item = items.get(dishId);
            String status = item.isPrepared() ? "✓ ГОТОВО" : "ГОТОВИТСЯ";
            System.out.printf("%d. %-25s x%d %s%n",
                    (i + 1), item.getDishName(), item.getQuantity(), status);
        }

        System.out.print("\nВыберите номер блюда для отметки готовности (1-" + dishIds.size() + "): ");
        int dishChoice = scanner.nextInt();
        scanner.nextLine();

        if (dishChoice < 1 || dishChoice > dishIds.size()) {
            System.out.println("Неверный выбор!");
            return;
        }

        String selectedDishId = dishIds.get(dishChoice - 1);
        CustomerOrderAggregate.OrderItem selectedItem = items.get(selectedDishId);

        if (selectedItem.isPrepared()) {
            System.out.println("✗ Это блюдо уже отмечено готовым!");
            return;
        }

        System.out.print("Подтвердить готовность блюда '" + selectedItem.getDishName() +
                "'? (да/нет): ");
        String confirm = scanner.nextLine();

        if (confirm.equalsIgnoreCase("да")) {
            try {
                handler.handle(new MarkDishPreparedCommand(orderId, selectedDishId));
                System.out.println("✓ Блюдо отмечено готовым!");
            } catch (Exception e) {
                System.out.println("✗ Ошибка: " + e.getMessage());
            }
        } else {
            System.out.println("✗ Отменено");
        }
    }

    private static void markDishPrepared(CustomerOrderCommandHandler handler, Scanner scanner) {
        System.out.print("Введите ID заказа: ");
        String orderId = scanner.nextLine();

        System.out.print("Введите ID блюда: ");
        String dishId = scanner.nextLine();

        System.out.print("Подтвердить готовность блюда? (да/нет): ");
        String confirm = scanner.nextLine();

        if (confirm.equalsIgnoreCase("да")) {
            try {
                handler.handle(new MarkDishPreparedCommand(orderId, dishId));
                System.out.println("✓ Блюдо отмечено готовым!");
            } catch (Exception e) {
                System.out.println("✗ Ошибка: " + e.getMessage());
            }
        } else {
            System.out.println("✗ Отменено");
        }
    }

    private static void completeOrder(CustomerOrderCommandHandler handler, Scanner scanner,
                                      InMemoryCustomerOrderCommandRepository commandRepo) {
        List<CustomerOrderAggregate> readyOrders = commandRepo.findByStatus("READY");

        if (readyOrders.isEmpty()) {
            System.out.println("Нет заказов, готовых к завершению");
            return;
        }

        System.out.println("\n=== ВЫБОР ЗАКАЗА ДЛЯ ЗАВЕРШЕНИЯ ===");
        for (int i = 0; i < readyOrders.size(); i++) {
            CustomerOrderAggregate order = readyOrders.get(i);
            System.out.printf("%d. Заказ #%-10s | Сумма: %.2f руб.%n",
                    (i + 1), order.getId(), order.getTotalAmount());
        }

        System.out.print("\nВыберите номер заказа (1-" + readyOrders.size() + "): ");
        int orderChoice = scanner.nextInt();
        scanner.nextLine();

        if (orderChoice < 1 || orderChoice > readyOrders.size()) {
            System.out.println("Неверный выбор!");
            return;
        }

        CustomerOrderAggregate selectedOrder = readyOrders.get(orderChoice - 1);
        String orderId = selectedOrder.getId();

        System.out.print("Подтвердить завершение заказа #" + orderId +
                "? (да/нет): ");
        String confirm = scanner.nextLine();

        if (confirm.equalsIgnoreCase("да")) {
            try {
                handler.handle(new CompleteOrderCommand(orderId));
                System.out.println("✓ Заказ завершен!");
            } catch (Exception e) {
                System.out.println("✗ Ошибка: " + e.getMessage());
            }
        } else {
            System.out.println("✗ Отменено");
        }
    }

    private static void cancelOrder(CustomerOrderCommandHandler handler, Scanner scanner,
                                    InMemoryCustomerOrderCommandRepository commandRepo) {
        // Можно отменять только заказы в статусе CREATED или PREPARING
        List<CustomerOrderAggregate> cancellableOrders = commandRepo.findAll().stream()
                .filter(order -> "CREATED".equals(order.getStatus()) ||
                        "PREPARING".equals(order.getStatus()))
                .toList();

        if (cancellableOrders.isEmpty()) {
            System.out.println("Нет заказов, которые можно отменить");
            return;
        }

        System.out.println("\n=== ВЫБОР ЗАКАЗА ДЛЯ ОТМЕНЫ ===");
        for (int i = 0; i < cancellableOrders.size(); i++) {
            CustomerOrderAggregate order = cancellableOrders.get(i);
            System.out.printf("%d. Заказ #%-10s | Статус: %-12s | Сумма: %.2f руб.%n",
                    (i + 1), order.getId(), order.getStatus(), order.getTotalAmount());
        }

        System.out.print("\nВыберите номер заказа (1-" + cancellableOrders.size() + "): ");
        int orderChoice = scanner.nextInt();
        scanner.nextLine();

        if (orderChoice < 1 || orderChoice > cancellableOrders.size()) {
            System.out.println("Неверный выбор!");
            return;
        }

        CustomerOrderAggregate selectedOrder = cancellableOrders.get(orderChoice - 1);
        String orderId = selectedOrder.getId();

        System.out.print("Подтвердить отмену заказа #" + orderId +
                " (статус: " + selectedOrder.getStatus() + ")? (да/нет): ");
        String confirm = scanner.nextLine();

        if (confirm.equalsIgnoreCase("да")) {
            try {
                handler.handle(new CancelOrderCommand(orderId));
                System.out.println("✓ Заказ отменен!");
            } catch (Exception e) {
                System.out.println("✗ Ошибка: " + e.getMessage());
            }
        } else {
            System.out.println("✗ Отменено");
        }
    }

    private static void cancelOrder(CustomerOrderCommandHandler handler, Scanner scanner) {
        System.out.print("Введите ID заказа для отмены: ");
        String orderId = scanner.nextLine();

        System.out.print("Подтвердить отмену заказа? (да/нет): ");
        String confirm = scanner.nextLine();

        if (confirm.equalsIgnoreCase("да")) {
            try {
                handler.handle(new CancelOrderCommand(orderId));
                System.out.println("✓ Заказ отменен!");
            } catch (Exception e) {
                System.out.println("✗ Ошибка: " + e.getMessage());
            }
        } else {
            System.out.println("✗ Отменено");
        }
    }

    private static void viewAllOrders(CustomerOrderQueryService queryService) {
        List<OrderView> orders = queryService.getAllOrders();

        if (orders.isEmpty()) {
            System.out.println("Нет заказов");
            return;
        }

        System.out.println("\n=== ВСЕ ЗАКАЗЫ ===");
        System.out.printf("%-12s %-10s %-15s %-12s %-10s %-10s%n",
                "ID", "Ресторан", "Клиент", "Создан", "Статус", "Сумма");
        System.out.println("------------------------------------------------------------------------");

        for (OrderView order : orders) {
            System.out.printf("%-12s %-10s %-15s %-12s %-10s %10.2f%n",
                    order.getId().substring(0, 8),
                    order.getRestaurantId(),
                    order.getCustomerId(),
                    order.getCreatedAt().toLocalTime(),
                    order.getStatus(),
                    order.getTotalAmount());
        }
    }

    private static void viewStatistics(CustomerOrderQueryService queryService) {
        CustomerOrderQueryService.OrderStatistics stats = queryService.getStatistics();

        System.out.println("\n=== СТАТИСТИКА ЗАКАЗОВ ===");
        System.out.println("Всего заказов: " + stats.getTotalOrders());
        System.out.println("Общая выручка: " + String.format("%.2f", stats.getTotalRevenue()) + " руб.");
        System.out.println("Готовятся сейчас: " + stats.getPreparingOrders());
        System.out.println("Завершено сегодня: " + stats.getCompletedToday());

        System.out.println("\nРаспределение по статусам:");
        stats.getOrdersByStatus().forEach((status, count) -> {
            System.out.printf("  %-12s: %3d заказов%n", status, count);
        });
    }

    private static void viewPopularDishes(CustomerOrderQueryService queryService) {
        Map<String, Integer> popularDishes = queryService.getPopularDishes(5);

        System.out.println("\n=== ПОПУЛЯРНЫЕ БЛЮДА (ТОП-5) ===");
        popularDishes.forEach((dish, count) -> {
            System.out.printf("  %-25s: %3d порций%n", dish, count);
        });
    }
}