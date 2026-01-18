package org.food;

import org.food.application.RestaurantInventoryService;
import org.food.domain.entities.*;
import org.food.domain.valueobjects.*;

import org.food.layered.*;
import org.food.cqrs.*;

import org.food.infrastructure.*;
import org.food.presentation.*;
import org.food.hexagonal.HexagonalSupplyDemo;

import java.time.LocalDateTime;
import java.util.*;

public class FastFoodNetworkApp {

    // Статические переменные для хранения данных между вызовами
    private static AllCQRSClasses.InMemoryCustomerOrderQueryRepository cqrsQueryRepo = null;
    private static AllCQRSClasses.InMemoryCustomerOrderCommandRepository cqrsCommandRepo = null;
    private static List<Supplier> suppliers = new ArrayList<>();
    private static List<Warehouse> warehouses = new ArrayList<>();
    private static List<Customer> customers = new ArrayList<>();
    private static List<SupplyOrder> supplyOrders = new ArrayList<>();

    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("FASTFOOD NETWORK SYSTEM");
        System.out.println("Управление сетью ресторанов быстрого питания");
        System.out.println("========================================");

        // Создание тестовых данных
        TestDataInitializer initializer = new TestDataInitializer();
        initializer.initialize();


        System.out.println("\n=== ТЕСТОВЫЕ ДАННЫЕ СОЗДАНЫ ===");
        System.out.println("Ресторанов: " + initializer.getRestaurants().size());
        System.out.println("Продуктов: " + initializer.getProducts().size());
        System.out.println("Блюд: " + initializer.getDishes().size());

        // Запуск демонстраций всех архитектурных паттернов
        runAllArchitecturePatterns(initializer);

        // Запуск консольного интерфейса
        startConsoleInterface(initializer);
    }

    private static void initializeTestData(TestDataInitializer initializer) {

        // Инициализация поставщиков
        initializeSuppliers();

        // Инициализация складов
        initializeWarehouses();

        // Инициализация клиентов
        initializeCustomers();

        // Инициализация заказов поставщикам
        initializeSupplyOrders();
    }

    private static void initializeCQRSData(TestDataInitializer initializer) {
        if (cqrsCommandRepo == null) {
            cqrsCommandRepo = new AllCQRSClasses.InMemoryCustomerOrderCommandRepository();
            cqrsQueryRepo = new AllCQRSClasses.InMemoryCustomerOrderQueryRepository();

            AllCQRSClasses.CustomerOrderEventBus eventBus = new AllCQRSClasses.CustomerOrderEventBus();
            AllCQRSClasses.CustomerOrderEventHandlerImpl eventHandler =
                    new AllCQRSClasses.CustomerOrderEventHandlerImpl(cqrsQueryRepo);
            eventBus.register(eventHandler);

            AllCQRSClasses.CustomerOrderCommandHandler commandHandler =
                    new AllCQRSClasses.CustomerOrderCommandHandler(cqrsCommandRepo, eventBus);

            try {
                // Создаем тестовые клиентские заказы
                commandHandler.handle(new AllCQRSClasses.CreateOrderCommand("R001",
                        AllCQRSClasses.CustomerIdGenerator.generateCustomerId()));
                commandHandler.handle(new AllCQRSClasses.CreateOrderCommand("R002",
                        AllCQRSClasses.CustomerIdGenerator.generateCustomerId()));
                commandHandler.handle(new AllCQRSClasses.CreateOrderCommand("R001",
                        AllCQRSClasses.CustomerIdGenerator.generateCustomerId()));

                // Получаем ID заказов и добавляем блюда
                List<AllCQRSClasses.CustomerOrderAggregate> allOrders = cqrsCommandRepo.findAll();
                if (!allOrders.isEmpty()) {
                    // В первый заказ добавляем блюда
                    String orderId1 = allOrders.get(0).getId();
                    if (!initializer.getDishes().isEmpty()) {
                        Dish dish1 = initializer.getDishes().get(0);
                        commandHandler.handle(new AllCQRSClasses.AddDishCommand(
                                orderId1, dish1.getId(), dish1.getName(), dish1.getPrice(), 2));

                        // Меняем статусы для демонстрации
                        commandHandler.handle(new AllCQRSClasses.StartPreparationCommand(orderId1));
                        commandHandler.handle(new AllCQRSClasses.CompleteOrderCommand(orderId1));
                    }

                    // Второй заказ остается в процессе
                    if (allOrders.size() > 1) {
                        String orderId2 = allOrders.get(1).getId();
                        if (initializer.getDishes().size() > 1) {
                            Dish dish2 = initializer.getDishes().get(1);
                            commandHandler.handle(new AllCQRSClasses.AddDishCommand(
                                    orderId2, dish2.getId(), dish2.getName(), dish2.getPrice(), 1));
                            commandHandler.handle(new AllCQRSClasses.StartPreparationCommand(orderId2));
                        }
                    }
                }
            } catch (Exception e) {
                System.out.println("Ошибка при инициализации CQRS данных: " + e.getMessage());
            }
        }
    }

    private static void initializeSuppliers() {
        if (suppliers.isEmpty()) {
            suppliers.add(new Supplier("SUP001", "МяснойПоставщик ООО", "+7-495-111-22-33",
                    List.of("P001", "P002"), "Москва"));
            suppliers.add(new Supplier("SUP002", "ОвощнаяКомпания АО", "+7-495-222-33-44",
                    List.of("P003", "P004", "P005"), "Санкт-Петербург"));
            suppliers.add(new Supplier("SUP003", "МолочныеПродукты", "+7-495-333-44-55",
                    List.of("P006", "P007"), "Москва"));
            suppliers.add(new Supplier("SUP004", "НапиткиИСоусы", "+7-495-444-55-66",
                    List.of("P008", "P009", "P010"), "Екатеринбург"));
        }
    }

    private static void initializeWarehouses() {
        if (warehouses.isEmpty()) {
            warehouses.add(new Warehouse("WH001", "Центральный склад Москва", "Москва", 5000));
            warehouses.add(new Warehouse("WH002", "Склад Северо-Запад", "Санкт-Петербург", 3000));
            warehouses.add(new Warehouse("WH003", "Склад Урал", "Екатеринбург", 2500));
            warehouses.add(new Warehouse("WH004", "Склад Поволжье", "Казань", 2000));
        }
    }

    private static void initializeCustomers() {
        if (customers.isEmpty()) {
            customers.add(new Customer("CUST1001", "Иван Иванов", "ivanov@mail.ru", "+7-911-111-11-11"));
            customers.add(new Customer("CUST1002", "Мария Петрова", "petrova@mail.ru", "+7-911-222-22-22"));
            customers.add(new Customer("CUST1003", "Алексей Сидоров", "sidorov@mail.ru", "+7-911-333-33-33"));
            customers.add(new Customer("CUST1004", "Елена Кузнецова", "kuznetsova@mail.ru", "+7-911-444-44-44"));
            customers.add(new Customer("CUST1005", "Дмитрий Васильев", "vasilev@mail.ru", "+7-911-555-55-55"));
        }
    }

    private static void initializeSupplyOrders() {
        if (supplyOrders.isEmpty()) {
            supplyOrders.add(new SupplyOrder("SO001", "SUP001", "WH001", LocalDateTime.now().minusDays(2),
                    "CONFIRMED", Map.of("P001", 100, "P002", 50)));
            supplyOrders.add(new SupplyOrder("SO002", "SUP002", "WH002", LocalDateTime.now().minusDays(1),
                    "PROCESSING", Map.of("P003", 200, "P004", 150)));
            supplyOrders.add(new SupplyOrder("SO003", "SUP003", "WH001", LocalDateTime.now(),
                    "PENDING", Map.of("P006", 80)));
            supplyOrders.add(new SupplyOrder("SO004", "SUP004", "WH003", LocalDateTime.now().minusHours(6),
                    "DELIVERED", Map.of("P008", 120, "P009", 100)));
        }
    }

    private static void runAllArchitecturePatterns(TestDataInitializer initializer) {

        // 1. Слоистая архитектура
        System.out.println("\n1. СЛОИСТАЯ АРХИТЕКТУРА (Инвентаризация)");
        System.out.println("------------------------------------------------");
        LayeredInventoryDemo.runDemo(initializer);

        // 2. Гексагональная архитектура
        System.out.println("\n2. ГЕКСАГОНАЛЬНАЯ АРХИТЕКТУРА (Заказы поставщикам)");
        System.out.println("------------------------------------------------");
        HexagonalSupplyDemo.runDemo(initializer);

        // 3. CQRS
        System.out.println("\n3. CQRS (Клиентские заказы)");
        System.out.println("------------------------------------------------");
        CQRSOrdersDemo.runDemo(initializer);
    }

    private static void startConsoleInterface(TestDataInitializer initializer) {
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("\n=== ГЛАВНОЕ МЕНЮ FASTFOOD NETWORK ===");
            System.out.println("1. Управление инвентаризацией (Слоистая архитектура)");
            System.out.println("2. Заказы поставщикам (Гексагональная архитектура)");
            System.out.println("3. Клиентские заказы (CQRS)");
            System.out.println("4. Просмотр статистики");
            System.out.println("0. Выход");
            System.out.print("Выберите опцию: ");

            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1:
                    startLayeredInventoryUI(initializer);
                    break;
                case 2:
                    startHexagonalSupplyUI(initializer);
                    break;
                case 3:
                    startCQRSUI(initializer);
                    break;
                case 4:
                    showStatistics(initializer);
                    break;
                case 0:
                    System.out.println("Выход из системы...");
                    return;
                default:
                    System.out.println("Неверный выбор!");
            }
        }
    }

    private static void startLayeredInventoryUI(TestDataInitializer initializer) {
        // Создаем инфраструктуру для слоистой архитектуры
        InMemoryRestaurantRepository restaurantRepository = new InMemoryRestaurantRepository();
        InMemoryProductRepository productRepository = new InMemoryProductRepository();

        List<Restaurant> restaurants = initializer.getRestaurants();
        List<Product> products = initializer.getProducts();

        // Добавляем тестовые данные
        for (Restaurant restaurant : restaurants) {
            restaurantRepository.save(restaurant);
        }

        for (Product product : products) {
            productRepository.save(product);
        }

        // Создаем сервис приложения с двумя репозиториями
        RestaurantInventoryService inventoryService = new RestaurantInventoryService(
                restaurantRepository, productRepository);

        // Запускаем UI, передаем каталог продуктов
        InventoryConsoleUI ui = new InventoryConsoleUI(inventoryService, initializer.getProductMap());
        ui.start();
    }

    private static void startHexagonalSupplyUI(TestDataInitializer initializer) {
        HexagonalSupplyDemo.runInteractiveDemo(initializer);
    }

    private static void startCQRSUI(TestDataInitializer initializer) {
        CQRSOrdersDemo.runInteractiveDemo(initializer);
    }

    private static void showStatistics(TestDataInitializer initializer) {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("СТАТИСТИКА СИСТЕМЫ FASTFOOD NETWORK");
        System.out.println("=".repeat(50));

        // 1. Основные данные
        System.out.println("\n1. ОСНОВНЫЕ СУЩНОСТИ:");
        System.out.printf("   • Рестораны: %d%n", initializer.getRestaurants().size());
        System.out.printf("   • Продукты: %d%n", initializer.getProducts().size());
        System.out.printf("   • Блюда: %d%n", initializer.getDishes().size());
        System.out.printf("   • Клиенты: %d%n", customers.size());
        System.out.printf("   • Поставщики: %d%n", suppliers.size());
        System.out.printf("   • Склады: %d%n", warehouses.size());

        // 2. Статистика клиентских заказов (CQRS)
        System.out.println("\n2. КЛИЕНТСКИЕ ЗАКАЗЫ:");
        if (cqrsQueryRepo != null) {
            List<AllCQRSClasses.OrderView> customerOrders = cqrsQueryRepo.findAll();
            System.out.printf("   • Всего заказов: %d%n", customerOrders.size());

            // Группировка по статусам
            Map<String, Integer> statusCount = new HashMap<>();
            for (AllCQRSClasses.OrderView order : customerOrders) {
                String status = order.getStatus();
                statusCount.put(status, statusCount.getOrDefault(status, 0) + 1);
            }

            if (!statusCount.isEmpty()) {
                System.out.println("   • По статусам:");
                statusCount.forEach((status, count) -> {
                    System.out.printf("     - %-15s: %d заказов%n", status, count);
                });
            }
        } else {
            System.out.println("   • Нет данных (CQRS не инициализирован)");
        }

        // 3. Статистика заказов поставщикам
        System.out.println("\n3. ЗАКАЗЫ ПОСТАВЩИКАМ:");
        System.out.printf("   • Всего заказов: %d%n", supplyOrders.size());

        // Группировка по статусам
        Map<String, Integer> supplyOrderStatusCount = new HashMap<>();
        for (SupplyOrder order : supplyOrders) {
            String status = order.getStatus();
            supplyOrderStatusCount.put(status, supplyOrderStatusCount.getOrDefault(status, 0) + 1);
        }

        if (!supplyOrderStatusCount.isEmpty()) {
            System.out.println("   • По статусам:");
            supplyOrderStatusCount.forEach((status, count) -> {
                System.out.printf("     - %-15s: %d заказов%n", status, count);
            });
        }

        // 4. Детали поставщиков
        System.out.println("\n4. ПОСТАВЩИКИ:");
        for (Supplier supplier : suppliers) {
            System.out.printf("   • %-20s (ID: %s) - %s%n",
                    supplier.getName(), supplier.getId(), supplier.getCity());
        }

        // 5. Детали складов
        System.out.println("\n5. СКЛАДЫ:");
        for (Warehouse warehouse : warehouses) {
            System.out.printf("   • %-25s (ID: %s) - %s (вместимость: %d)%n",
                    warehouse.getName(), warehouse.getId(), warehouse.getLocation(), warehouse.getCapacity());
        }

        // 6. Инвентаризация первого ресторана
        System.out.println("\n6. ИНВЕНТАРИЗАЦИЯ (пример первого ресторана):");
        if (!initializer.getRestaurants().isEmpty()) {
            Restaurant firstRestaurant = initializer.getRestaurants().get(0);
            System.out.printf("   • Ресторан: %s (%s)%n", firstRestaurant.getName(), firstRestaurant.getCity());
            Map<String, Quantity> inventory = firstRestaurant.getInventory();
            System.out.printf("   • Продуктов в запасах: %d%n", inventory.size());

            // Подсчет критических запасов
            if (!inventory.isEmpty()) {
                long criticalCount = inventory.entrySet().stream()
                        .filter(entry -> {
                            Product product = initializer.getProductMap().get(entry.getKey());
                            return product != null && product.isCriticalLevel(entry.getValue());
                        })
                        .count();
                System.out.printf("   • Критических запасов: %d%n", criticalCount);
            }
        }

        System.out.println("\n" + "=".repeat(50));
        System.out.println("Статистика обновлена: " + LocalDateTime.now());
        System.out.println("=".repeat(50));
    }

    // Вспомогательные классы для статистики
    static class Supplier {
        private String id;
        private String name;
        private String phone;
        private List<String> products;
        private String city;

        public Supplier(String id, String name, String phone, List<String> products, String city) {
            this.id = id;
            this.name = name;
            this.phone = phone;
            this.products = products;
            this.city = city;
        }

        public String getId() { return id; }
        public String getName() { return name; }
        public String getPhone() { return phone; }
        public List<String> getProducts() { return products; }
        public String getCity() { return city; }
    }

    static class Warehouse {
        private String id;
        private String name;
        private String location;
        private int capacity;

        public Warehouse(String id, String name, String location, int capacity) {
            this.id = id;
            this.name = name;
            this.location = location;
            this.capacity = capacity;
        }

        public String getId() { return id; }
        public String getName() { return name; }
        public String getLocation() { return location; }
        public int getCapacity() { return capacity; }
    }

    static class Customer {
        private String id;
        private String name;
        private String email;
        private String phone;

        public Customer(String id, String name, String email, String phone) {
            this.id = id;
            this.name = name;
            this.email = email;
            this.phone = phone;
        }

        public String getId() { return id; }
        public String getName() { return name; }
        public String getEmail() { return email; }
        public String getPhone() { return phone; }
    }

    static class SupplyOrder {
        private String id;
        private String supplierId;
        private String warehouseId;
        private LocalDateTime orderDate;
        private String status; // PENDING, CONFIRMED, PROCESSING, DELIVERED, CANCELLED
        private Map<String, Integer> products;

        public SupplyOrder(String id, String supplierId, String warehouseId,
                           LocalDateTime orderDate, String status, Map<String, Integer> products) {
            this.id = id;
            this.supplierId = supplierId;
            this.warehouseId = warehouseId;
            this.orderDate = orderDate;
            this.status = status;
            this.products = products;
        }

        public String getId() { return id; }
        public String getSupplierId() { return supplierId; }
        public String getWarehouseId() { return warehouseId; }
        public LocalDateTime getOrderDate() { return orderDate; }
        public String getStatus() { return status; }
        public Map<String, Integer> getProducts() { return products; }
    }
}