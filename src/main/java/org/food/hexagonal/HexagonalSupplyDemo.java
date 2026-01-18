package org.food.hexagonal;

import org.food.TestDataInitializer;
import org.food.domain.aggregates.SupplyOrder;
import org.food.domain.entities.Product;
import org.food.domain.entities.Restaurant;
import org.food.domain.valueobjects.Quantity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class HexagonalSupplyDemo {

    public static void runDemo(TestDataInitializer initializer) {
        System.out.println("Демонстрация гексагональной архитектуры для заказов поставщикам");
        System.out.println("Порты и адаптеры, зависимость от ядра вовнутрь");

        // 1. Создаем исходящий адаптер (репозиторий)
        InMemorySupplyAdapter outputAdapter = new InMemorySupplyAdapter();

        // 2. Создаем ядро (доменный сервис)
        SupplyOrderService service = new SupplyOrderService(outputAdapter);

        // 3. Создаем входящий адаптер (UI/API)
        ConsoleSupplyAdapter inputAdapter = new ConsoleSupplyAdapter(service);

        // Тестируем создание заказа
        System.out.println("\n1. Создание заказа поставщику:");

        Map<String, SupplyOrderService.OrderItem> orderItems = new HashMap<>();
        orderItems.put("P001", new SupplyOrderService.OrderItem(new Quantity(50, "кг"), 480.0)); // Говядина
        orderItems.put("P005", new SupplyOrderService.OrderItem(new Quantity(200, "шт"), 45.0)); // Булочки
        orderItems.put("P008", new SupplyOrderService.OrderItem(new Quantity(100, "л"), 75.0)); // Кола

        SupplyOrder order = inputAdapter.createOrder("SUP001", "WH001", orderItems);
        System.out.println("Заказ создан: #" + order.getId());
        System.out.println("Поставщик: " + outputAdapter.getAllSuppliers().get("SUP001"));
        System.out.println("Склад: " + outputAdapter.getAllWarehouses().get("WH001"));
        System.out.println("Сумма заказа: " + order.getOrderTotal() + " руб.");
        System.out.println("Статус: " + order.getStatus());

        // Подтверждение заказа
        System.out.println("\n2. Подтверждение заказа:");
        inputAdapter.confirmOrder(order.getId());
        System.out.println("Статус после подтверждения: " + order.getStatus());

        // Получение товаров
        System.out.println("\n3. Получение товаров:");
        System.out.println("Получено 45 кг говядины (из 50):");
        inputAdapter.receiveProduct(order.getId(), "P001", new Quantity(45, "кг"));

        System.out.println("Получено 200 булочек:");
        inputAdapter.receiveProduct(order.getId(), "P005", new Quantity(200, "шт"));

        System.out.println("Получено 100 л колы:");
        inputAdapter.receiveProduct(order.getId(), "P008", new Quantity(100, "л"));

        System.out.println("\nИтоговый статус заказа: " + order.getStatus());
        System.out.println("Все линии заказа получены: " +
                order.getOrderLines().values().stream().allMatch(SupplyOrder.OrderLine::isReceived));

        // Показываем список всех заказов
        System.out.println("\n4. Список всех заказов:");
        outputAdapter.displayOrderSummary();

        System.out.println("\nДемонстрация завершена успешно!");
    }

    public static void runInteractiveDemo(TestDataInitializer initializer) {
        Scanner scanner = new Scanner(System.in);

        // Инициализация
        InMemorySupplyAdapter outputAdapter = new InMemorySupplyAdapter();
        SupplyOrderService service = new SupplyOrderService(outputAdapter);
        ConsoleSupplyAdapter inputAdapter = new ConsoleSupplyAdapter(service);

        while (true) {
            System.out.println("\n=== ГЕКСАГОНАЛЬНАЯ АРХИТЕКТУРА: ЗАКАЗЫ ПОСТАВЩИКАМ ===");
            System.out.println("1. Создать новый заказ");
            System.out.println("2. Подтвердить заказ");
            System.out.println("3. Получить товар");
            System.out.println("4. Просмотреть заказ");
            System.out.println("5. Список всех заказов");
            System.out.println("0. Назад");
            System.out.print("Выберите опцию: ");

            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1:
                    createNewOrder(inputAdapter, scanner, initializer, outputAdapter);
                    break;
                case 2:
                    confirmOrder(inputAdapter, scanner, outputAdapter);
                    break;
                case 3:
                    receiveProduct(inputAdapter, scanner, outputAdapter);
                    break;
                case 4:
                    viewOrderDetails(inputAdapter, scanner, outputAdapter);
                    break;
                case 5:
                    listAllOrders(outputAdapter, scanner);
                    break;
                case 0:
                    return;
                default:
                    System.out.println("Неверный выбор!");
            }
        }
    }

    private static void createNewOrder(ConsoleSupplyAdapter adapter, Scanner scanner,
                                       TestDataInitializer initializer,
                                       InMemorySupplyAdapter outputAdapter) {

        // Показываем список поставщиков с нумерацией
        System.out.println("\n=== ВЫБОР ПОСТАВЩИКА ===");
        Map<String, String> suppliers = outputAdapter.getAllSuppliers();
        List<String> supplierIds = new ArrayList<>(suppliers.keySet());

        for (int i = 0; i < supplierIds.size(); i++) {
            String id = supplierIds.get(i);
            System.out.printf("%d. %-30s (ID: %s)%n",
                    (i + 1), suppliers.get(id), id);
        }

        System.out.print("\nВыберите номер поставщика (1-" + supplierIds.size() + "): ");
        int supplierChoice = scanner.nextInt();
        scanner.nextLine();

        if (supplierChoice < 1 || supplierChoice > supplierIds.size()) {
            System.out.println("Неверный выбор!");
            return;
        }

        String supplierId = supplierIds.get(supplierChoice - 1);
        System.out.println("Выбран: " + suppliers.get(supplierId));

        // Показываем список складов с нумерацией
        System.out.println("\n=== ВЫБОР СКЛАДА ===");
        Map<String, String> warehouses = outputAdapter.getAllWarehouses();
        List<String> warehouseIds = new ArrayList<>(warehouses.keySet());

        for (int i = 0; i < warehouseIds.size(); i++) {
            String id = warehouseIds.get(i);
            System.out.printf("%d. %-30s (ID: %s)%n",
                    (i + 1), warehouses.get(id), id);
        }

        System.out.print("\nВыберите номер склада (1-" + warehouseIds.size() + "): ");
        int warehouseChoice = scanner.nextInt();
        scanner.nextLine();

        if (warehouseChoice < 1 || warehouseChoice > warehouseIds.size()) {
            System.out.println("Неверный выбор!");
            return;
        }

        String warehouseId = warehouseIds.get(warehouseChoice - 1);
        System.out.println("Выбран: " + warehouses.get(warehouseId));

        // Выбор продуктов
        Map<String, SupplyOrderService.OrderItem> items = selectOrderItems(scanner, initializer);

        if (items.isEmpty()) {
            System.out.println("Заказ не создан: нет товаров");
            return;
        }

        // Подтверждение заказа
        System.out.println("\n=== ПОДТВЕРЖДЕНИЕ ЗАКАЗА ===");
        System.out.println("Поставщик: " + suppliers.get(supplierId));
        System.out.println("Склад: " + warehouses.get(warehouseId));
        System.out.println("Количество позиций: " + items.size());

        double estimatedTotal = items.values().stream()
                .mapToDouble(item -> item.quantity.getValue() * item.unitPrice)
                .sum();
        System.out.println("Ориентировочная сумма: " + estimatedTotal + " руб.");

        System.out.print("\nПодтвердить создание заказа? (да/нет): ");
        String confirm = scanner.nextLine();

        if (confirm.equalsIgnoreCase("да")) {
            try {
                SupplyOrder order = adapter.createOrder(supplierId, warehouseId, items);
                System.out.println("\n✓ ЗАКАЗ УСПЕШНО СОЗДАН!");
                System.out.println("ID заказа: " + order.getId());
                System.out.println("Статус: " + order.getStatus());
                System.out.println("Итоговая сумма: " + order.getOrderTotal() + " руб.");
            } catch (Exception e) {
                System.out.println("✗ Ошибка при создании заказа: " + e.getMessage());
            }
        } else {
            System.out.println("✗ Создание заказа отменено");
        }
    }

    private static Map<String, SupplyOrderService.OrderItem> selectOrderItems(Scanner scanner,
                                                                              TestDataInitializer initializer) {
        Map<String, SupplyOrderService.OrderItem> items = new HashMap<>();

        System.out.println("\n=== ВЫБОР ПРОДУКТОВ ===");
        List<Product> products = initializer.getProducts();

        System.out.println("\nДобавление товаров в заказ (0 для завершения):");
        while (true) {
            // Показываем продукты с нумерацией
            for (int i = 0; i < products.size(); i++) {
                Product p = products.get(i);
                System.out.printf("%d. %-20s (ID: %-5s) Цена: %6.2f руб. | Ед: %-5s%n",
                        (i + 1), p.getName(), p.getId(), p.getUnitPrice(),
                        p.getMinimumStock().getUnit());
            }

            System.out.print("\nВыберите номер продукта (1-" + products.size() + ", 0 для завершения): ");
            int productChoice = scanner.nextInt();
            if (productChoice == 0) break;

            if (productChoice < 1 || productChoice > products.size()) {
                System.out.println("Неверный выбор!");
                continue;
            }

            Product selected = products.get(productChoice - 1);

            System.out.print("Введите количество: ");
            int quantity = scanner.nextInt();

            System.out.print("Введите цену за единицу (рекомендуемая: " + selected.getUnitPrice() + "): ");
            double price = scanner.nextDouble();
            scanner.nextLine(); // Очистка буфера

            // Используем ту же единицу измерения, что и минимальный запас
            Quantity qty = new Quantity(quantity, selected.getMinimumStock().getUnit());
            items.put(selected.getId(), new SupplyOrderService.OrderItem(qty, price));

            System.out.println("✓ Добавлено: " + selected.getName() + " x " + quantity +
                    " по цене " + price + " руб./ед.");

            System.out.print("Добавить еще товары? (да/нет): ");
            if (!scanner.nextLine().equalsIgnoreCase("да")) {
                break;
            }
        }

        return items;
    }

    private static void confirmOrder(ConsoleSupplyAdapter adapter, Scanner scanner,
                                     InMemorySupplyAdapter outputAdapter) {
        // Показываем список заказов для подтверждения
        List<SupplyOrder> allOrders = outputAdapter.getAllOrders();

        if (allOrders.isEmpty()) {
            System.out.println("Нет доступных заказов");
            return;
        }

        // Фильтруем только созданные заказы (можно подтверждать)
        List<SupplyOrder> pendingOrders = allOrders.stream()
                .filter(order -> order.getStatus().getValue().equals("CREATED"))
                .toList();

        if (pendingOrders.isEmpty()) {
            System.out.println("Нет заказов, ожидающих подтверждения");
            return;
        }

        System.out.println("\n=== ВЫБОР ЗАКАЗА ДЛЯ ПОДТВЕРЖДЕНИЯ ===");
        for (int i = 0; i < pendingOrders.size(); i++) {
            SupplyOrder order = pendingOrders.get(i);
            System.out.printf("%d. Заказ #%-10s | Поставщик: %-20s | Сумма: %8.2f руб.%n",
                    (i + 1), order.getId(),
                    outputAdapter.getAllSuppliers().getOrDefault(order.getSupplierId(), order.getSupplierId()),
                    order.getOrderTotal());
        }

        System.out.print("\nВыберите номер заказа для подтверждения (1-" + pendingOrders.size() + "): ");
        int orderChoice = scanner.nextInt();
        scanner.nextLine();

        if (orderChoice < 1 || orderChoice > pendingOrders.size()) {
            System.out.println("Неверный выбор!");
            return;
        }

        SupplyOrder selectedOrder = pendingOrders.get(orderChoice - 1);

        // Подтверждение
        System.out.println("\n=== ПОДТВЕРЖДЕНИЕ ===");
        System.out.println("Заказ: #" + selectedOrder.getId());
        System.out.println("Поставщик: " + outputAdapter.getAllSuppliers().getOrDefault(
                selectedOrder.getSupplierId(), selectedOrder.getSupplierId()));
        System.out.println("Сумма: " + selectedOrder.getOrderTotal() + " руб.");

        System.out.print("\nПодтвердить заказ? (да/нет): ");
        String confirm = scanner.nextLine();

        if (confirm.equalsIgnoreCase("да")) {
            try {
                adapter.confirmOrder(selectedOrder.getId());
                System.out.println("✓ Заказ успешно подтвержден!");
            } catch (Exception e) {
                System.out.println("✗ Ошибка: " + e.getMessage());
            }
        } else {
            System.out.println("✗ Подтверждение отменено");
        }
    }

    private static void receiveProduct(ConsoleSupplyAdapter adapter, Scanner scanner,
                                       InMemorySupplyAdapter outputAdapter) {
        // Показываем список подтвержденных заказов
        List<SupplyOrder> allOrders = outputAdapter.getAllOrders();

        List<SupplyOrder> confirmedOrders = allOrders.stream()
                .filter(order -> order.getStatus().getValue().equals("CONFIRMED"))
                .toList();

        if (confirmedOrders.isEmpty()) {
            System.out.println("Нет подтвержденных заказов для получения товаров");
            return;
        }

        System.out.println("\n=== ВЫБОР ЗАКАЗА ДЛЯ ПОЛУЧЕНИЯ ТОВАРА ===");
        for (int i = 0; i < confirmedOrders.size(); i++) {
            SupplyOrder order = confirmedOrders.get(i);
            System.out.printf("%d. Заказ #%-10s | Поставщик: %-20s | Позиций: %d%n",
                    (i + 1), order.getId(),
                    outputAdapter.getAllSuppliers().getOrDefault(order.getSupplierId(), order.getSupplierId()),
                    order.getOrderLines().size());
        }

        System.out.print("\nВыберите номер заказа (1-" + confirmedOrders.size() + "): ");
        int orderChoice = scanner.nextInt();
        scanner.nextLine();

        if (orderChoice < 1 || orderChoice > confirmedOrders.size()) {
            System.out.println("Неверный выбор!");
            return;
        }

        SupplyOrder selectedOrder = confirmedOrders.get(orderChoice - 1);

        // Выбор продукта из заказа
        System.out.println("\n=== ВЫБОР ПРОДУКТА ДЛЯ ПОЛУЧЕНИЯ ===");
        List<SupplyOrder.OrderLine> orderLines = new ArrayList<>(selectedOrder.getOrderLines().values());

        for (int i = 0; i < orderLines.size(); i++) {
            SupplyOrder.OrderLine line = orderLines.get(i);
            boolean isReceived = line.isReceived();
            String status = isReceived ? "✓ ПОЛУЧЕНО" : "ОЖИДАЕТСЯ";

            System.out.printf("%d. Продукт: %-10s | Заказано: %-10s | %s%n",
                    (i + 1), line.getProductId(), line.getQuantity(), status);
        }

        System.out.print("\nВыберите номер продукта (1-" + orderLines.size() + "): ");
        int productChoice = scanner.nextInt();
        scanner.nextLine();

        if (productChoice < 1 || productChoice > orderLines.size()) {
            System.out.println("Неверный выбор!");
            return;
        }

        SupplyOrder.OrderLine selectedLine = orderLines.get(productChoice - 1);

        if (selectedLine.isReceived()) {
            System.out.println("✗ Этот продукт уже получен!");
            return;
        }

        // Ввод количества
        System.out.print("Введите полученное количество (заказано: " +
                selectedLine.getQuantity().getValue() + " " +
                selectedLine.getQuantity().getUnit() + "): ");
        int quantity = scanner.nextInt();

        System.out.print("Введите единицу измерения (" + selectedLine.getQuantity().getUnit() + "): ");
        String unit = scanner.next();
        scanner.nextLine();

        // Подтверждение
        System.out.println("\n=== ПОДТВЕРЖДЕНИЕ ===");
        System.out.println("Заказ: #" + selectedOrder.getId());
        System.out.println("Продукт: " + selectedLine.getProductId());
        System.out.println("Получено: " + quantity + " " + unit +
                " (из " + selectedLine.getQuantity().getValue() + ")");

        System.out.print("\nПодтвердить получение? (да/нет): ");
        String confirm = scanner.nextLine();

        if (confirm.equalsIgnoreCase("да")) {
            try {
                adapter.receiveProduct(selectedOrder.getId(), selectedLine.getProductId(),
                        new Quantity(quantity, unit));
                System.out.println("✓ Товар успешно получен!");
            } catch (Exception e) {
                System.out.println("✗ Ошибка: " + e.getMessage());
            }
        } else {
            System.out.println("✗ Получение отменено");
        }
    }

    // Переименован, чтобы избежать дублирования (было viewOrder)
    private static void viewOrderDetails(ConsoleSupplyAdapter adapter, Scanner scanner,
                                         InMemorySupplyAdapter outputAdapter) {
        // Показываем список всех заказов
        List<SupplyOrder> allOrders = outputAdapter.getAllOrders();

        if (allOrders.isEmpty()) {
            System.out.println("Нет созданных заказов");
            return;
        }

        System.out.println("\n=== ВЫБОР ЗАКАЗА ДЛЯ ПРОСМОТРА ===");
        for (int i = 0; i < allOrders.size(); i++) {
            SupplyOrder order = allOrders.get(i);
            System.out.printf("%d. Заказ #%-10s | Статус: %-12s | Сумма: %8.2f руб.%n",
                    (i + 1), order.getId(), order.getStatus(), order.getOrderTotal());
        }

        System.out.print("\nВыберите номер заказа (1-" + allOrders.size() + "): ");
        int orderChoice = scanner.nextInt();
        scanner.nextLine();

        if (orderChoice < 1 || orderChoice > allOrders.size()) {
            System.out.println("Неверный выбор!");
            return;
        }

        SupplyOrder selectedOrder = allOrders.get(orderChoice - 1);

        // Показываем детали заказа
        System.out.println("\n=== ДЕТАЛИ ЗАКАЗА #" + selectedOrder.getId() + " ===");
        System.out.println("Поставщик: " + outputAdapter.getAllSuppliers().getOrDefault(
                selectedOrder.getSupplierId(), selectedOrder.getSupplierId()));
        System.out.println("Склад: " + outputAdapter.getAllWarehouses().getOrDefault(
                selectedOrder.getWarehouseId(), selectedOrder.getWarehouseId()));
        System.out.println("Дата создания: " + selectedOrder.getOrderDate());
        System.out.println("Статус: " + selectedOrder.getStatus());
        System.out.println("Общая сумма: " + selectedOrder.getOrderTotal() + " руб.");

        System.out.println("\nПозиции заказа:");
        System.out.println("------------------------------------------------");
        selectedOrder.getOrderLines().values().forEach(line -> {
            String status = line.isReceived() ? "✓ ПОЛУЧЕНО" : "ОЖИДАЕТСЯ";
            System.out.printf("  Продукт: %-10s | Заказано: %-10s | Получено: %-10s | Цена: %6.2f руб. | %s%n",
                    line.getProductId(), line.getQuantity(),
                    line.getReceivedQuantity(), line.getUnitPrice(), status);
        });
    }

    // Удаляем этот дублирующий метод (у вас было два метода receiveProduct)
    // private static void receiveProduct(ConsoleSupplyAdapter adapter, Scanner scanner) {
    //     // Этот метод дублирует предыдущий, удаляем его
    // }

    // Удаляем этот дублирующий метод (у вас было два метода viewOrder)
    // private static void viewOrder(ConsoleSupplyAdapter adapter, Scanner scanner,
    //                               InMemorySupplyAdapter outputAdapter) {
    //     // Этот метод дублирует viewOrderDetails, удаляем его
    // }

    private static void listAllOrders(InMemorySupplyAdapter adapter, Scanner scanner) {
        adapter.displayOrderSummary();

        List<SupplyOrder> allOrders = adapter.getAllOrders();
        if (allOrders.isEmpty()) {
            return;
        }

        System.out.print("\nПоказать детальную информацию по заказу? (да/нет): ");
        String choice = scanner.nextLine();

        if (choice.equalsIgnoreCase("да")) {
            System.out.println("\nВыберите номер заказа для просмотра деталей:");
            for (int i = 0; i < allOrders.size(); i++) {
                SupplyOrder order = allOrders.get(i);
                System.out.printf("%d. Заказ #%-10s%n", (i + 1), order.getId());
            }

            System.out.print("\nВыберите номер (1-" + allOrders.size() + "): ");
            int orderChoice = scanner.nextInt();
            scanner.nextLine();

            if (orderChoice >= 1 && orderChoice <= allOrders.size()) {
                SupplyOrder order = allOrders.get(orderChoice - 1);
                displayOrderDetails(order, adapter);
            } else {
                System.out.println("Неверный выбор!");
            }
        }
    }

    private static void displayOrderDetails(SupplyOrder order, InMemorySupplyAdapter adapter) {
        System.out.println("\n=== ДЕТАЛИ ЗАКАЗА #" + order.getId() + " ===");
        System.out.println("Поставщик: " + adapter.getAllSuppliers().getOrDefault(
                order.getSupplierId(), order.getSupplierId()));
        System.out.println("Склад: " + adapter.getAllWarehouses().getOrDefault(
                order.getWarehouseId(), order.getWarehouseId()));
        System.out.println("Дата создания: " + order.getOrderDate());
        System.out.println("Статус: " + order.getStatus());
        System.out.println("Общая сумма: " + order.getOrderTotal() + " руб.");

        System.out.println("\nПозиции заказа:");
        System.out.println("------------------------------------------------");
        order.getOrderLines().values().forEach(line -> {
            System.out.printf("  Продукт: %s | Заказано: %s | Получено: %s | Цена: %.2f руб./ед.%n",
                    line.getProductId(), line.getQuantity(),
                    line.getReceivedQuantity(), line.getUnitPrice());
        });
    }
}