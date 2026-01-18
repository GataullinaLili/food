package org.food.presentation;

import org.food.application.RestaurantInventoryService;
import org.food.domain.entities.Product;
import org.food.domain.entities.Restaurant;
import org.food.domain.valueobjects.Quantity;
import org.food.domain.valueobjects.TemperatureMode;

import java.util.*;

public class InventoryConsoleUI {
    private final RestaurantInventoryService service;
    private final Map<String, Product> productCatalog;
    private final Scanner scanner;

    public InventoryConsoleUI(RestaurantInventoryService service, Map<String, Product> productCatalog) {
        this.service = service;
        this.productCatalog = productCatalog;
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        while (true) {
            showMainMenu();
            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1:
                    showAllRestaurants();
                    break;
                case 2:
                    showRestaurantInventory();
                    break;
                case 3:
                    addProductToInventory();
                    break;
                case 4:
                    removeProductFromInventory();
                    break;
                case 5:
                    checkLowStock();
                    break;
                case 6:
                    searchProductByName();
                    break;
                case 7:
                    addNewProductToSystem();
                    break;
                case 0:
                    System.out.println("Возврат в главное меню...");
                    return;
                default:
                    System.out.println("Неверный выбор!");
            }
        }
    }

    private void showMainMenu() {
        System.out.println("\n=== УПРАВЛЕНИЕ ИНВЕНТАРИЗАЦИЕЙ ===");
        System.out.println("1. Показать все рестораны");
        System.out.println("2. Показать инвентарь ресторана");
        System.out.println("3. Добавить продукт в инвентарь");
        System.out.println("4. Удалить продукт из инвентаря");
        System.out.println("5. Проверить низкие запасы");
        System.out.println("6. Найти продукт по названию");
        System.out.println("7. Добавить новый продукт в систему");
        System.out.println("0. Назад");
        System.out.print("Выберите опцию: ");
    }

    private void showAllRestaurants() {
        List<Restaurant> restaurants = service.getAllRestaurants();

        if (restaurants.isEmpty()) {
            System.out.println("Нет ресторанов в системе");
            return;
        }

        System.out.println("\n=== ВСЕ РЕСТОРАНЫ ===");
        System.out.printf("%-8s %-25s %-15s %-12s%n", "ID", "Название", "Город", "Тел.");
        System.out.println("------------------------------------------------------------------------");

        for (Restaurant restaurant : restaurants) {
            System.out.printf("%-8s %-25s %-15s %-12s%n",
                    restaurant.getId(),
                    restaurant.getName(),
                    restaurant.getCity(),
                    restaurant.getPhone()
            );
        }
    }

    private void showRestaurantInventory() {
        List<Restaurant> restaurantsList = service.getAllRestaurants();

        if (restaurantsList.isEmpty()) {
            System.out.println("Нет ресторанов в системе");
            return;
        }

        // Показываем пронумерованный список ресторанов
        System.out.println("\n=== ВЫБОР РЕСТОРАНА ===");
        for (int i = 0; i < restaurantsList.size(); i++) {
            Restaurant r = restaurantsList.get(i);
            System.out.printf("%d. %-25s (ID: %-5s) Город: %-15s Тел: %s%n",
                    (i + 1), r.getName(), r.getId(), r.getCity(), r.getPhone());
        }

        System.out.print("\nВыберите номер ресторана (1-" + restaurantsList.size() + "): ");
        int restaurantChoice = scanner.nextInt();
        scanner.nextLine(); // потребляем остаток строки

        if (restaurantChoice < 1 || restaurantChoice > restaurantsList.size()) {
            System.out.println("Неверный выбор!");
            return;
        }

        Restaurant selectedRestaurant = restaurantsList.get(restaurantChoice - 1);
        String restaurantId = selectedRestaurant.getId();

        try {
            Map<String, Quantity> inventory = service.getRestaurantInventory(restaurantId);

            if (inventory.isEmpty()) {
                System.out.println("Запас продуктов ресторана '" + selectedRestaurant.getName() + "' пуст");
                return;
            }

            System.out.println("\n=== Запас продуктов РЕСТОРАНА: " + selectedRestaurant.getName() + " ===");
            System.out.printf("%-20s %-15s %-10s%n", "Продукт", "Количество", "Ед. изм.");
            System.out.println("--------------------------------------------------");

            for (Map.Entry<String, Quantity> entry : inventory.entrySet()) {
                String productId = entry.getKey();
                Product product = productCatalog.get(productId);
                String productName = (product != null) ? product.getName() : productId;

                System.out.printf("%-20s %-15d %-10s%n",
                        productName,
                        entry.getValue().getValue(),
                        entry.getValue().getUnit()
                );
            }
        } catch (Exception e) {
            System.out.println("Ошибка при загрузке инвентаря: " + e.getMessage());
        }
    }

    private void addProductToInventory() {
        // Показываем список ресторанов с нумерацией
        System.out.println("\n=== ВЫБОР РЕСТОРАНА ===");
        List<Restaurant> restaurantsList = service.getAllRestaurants();

        if (restaurantsList.isEmpty()) {
            System.out.println("Нет ресторанов в системе");
            return;
        }

        for (int i = 0; i < restaurantsList.size(); i++) {
            Restaurant r = restaurantsList.get(i);
            System.out.printf("%d. %-25s (ID: %-5s) Город: %-15s Тел: %s%n",
                    (i + 1), r.getName(), r.getId(), r.getCity(), r.getPhone());
        }

        System.out.print("\nВыберите номер ресторана (1-" + restaurantsList.size() + "): ");
        int restaurantChoice = scanner.nextInt();
        scanner.nextLine();

        if (restaurantChoice < 1 || restaurantChoice > restaurantsList.size()) {
            System.out.println("Неверный выбор!");
            return;
        }

        Restaurant selectedRestaurant = restaurantsList.get(restaurantChoice - 1);
        String restaurantId = selectedRestaurant.getId();

        System.out.println("\nВыбран ресторан: " + selectedRestaurant.getName());
        System.out.println("Адрес: " + selectedRestaurant.getAddress());
        System.out.println("Город: " + selectedRestaurant.getCity());

        // Показываем доступные продукты с нумерацией
        System.out.println("\n=== ВЫБОР ПРОДУКТА ===");
        List<Product> products = new ArrayList<>(productCatalog.values());
        for (int i = 0; i < products.size(); i++) {
            Product p = products.get(i);
            System.out.printf("%d. %-20s (ID: %-5s) Категория: %-10s Цена: %6.2f руб.%n",
                    (i + 1), p.getName(), p.getId(), p.getCategory(), p.getUnitPrice());
        }

        System.out.print("\nВыберите номер продукта (1-" + products.size() + "): ");
        int productChoice = scanner.nextInt();
        scanner.nextLine();

        if (productChoice < 1 || productChoice > products.size()) {
            System.out.println("Неверный выбор!");
            return;
        }

        Product selectedProduct = products.get(productChoice - 1);
        String productId = selectedProduct.getId();

        System.out.println("\n=== ПОДРОБНАЯ ИНФОРМАЦИЯ ===");
        System.out.println("Продукт: " + selectedProduct.getName());
        System.out.println("ID: " + selectedProduct.getId());
        System.out.println("Категория: " + selectedProduct.getCategory());
        System.out.println("Температура хранения: " + selectedProduct.getStorageTemperature().getDescription());
        System.out.println("Срок годности: " + selectedProduct.getShelfLifeDays() + " дней");
        System.out.println("Минимальный запас: " + selectedProduct.getMinimumStock());
        System.out.println("Оптимальный запас: " + selectedProduct.getOptimalStock());
        System.out.println("Критический уровень: " + selectedProduct.getCriticalStockLevel());
        System.out.println("Рекомендуемая единица измерения: " + selectedProduct.getMinimumStock().getUnit());

        // Показываем текущий запас (если есть)
        try {
            Map<String, Quantity> currentInventory = service.getRestaurantInventory(restaurantId);
            if (currentInventory.containsKey(productId)) {
                Quantity currentQty = currentInventory.get(productId);
                System.out.println("Текущий запас: " + currentQty);
                System.out.println("Требуется пополнение: " +
                        (selectedProduct.needsReordering(currentQty) ? "ДА" : "нет"));
            }
        } catch (Exception e) {
            // Игнорируем, если нет инвентаря
        }

        System.out.print("\nВведите количество для добавления: ");
        int quantityValue = scanner.nextInt();

        System.out.print("Введите единицу измерения (" + selectedProduct.getMinimumStock().getUnit() + "): ");
        String unit = scanner.next();
        scanner.nextLine();

        try {
            Quantity quantity = new Quantity(quantityValue, unit);
            service.addProductToInventory(restaurantId, productId, quantity);
            System.out.println("\n✓ УСПЕШНО ДОБАВЛЕНО!");
            System.out.println("В ресторан: " + selectedRestaurant.getName());
            System.out.println("Продукт: " + selectedProduct.getName());
            System.out.println("Количество: " + quantity);

            // Показываем обновленный инвентарь
            System.out.println("\nТекущий инвентарь ресторана '" + selectedRestaurant.getName() + "':");
            Map<String, Quantity> updatedInventory = service.getRestaurantInventory(restaurantId);
            updatedInventory.forEach((id, qty) -> {
                Product p = productCatalog.get(id);
                String productName = (p != null) ? p.getName() : id;
                System.out.println("  - " + productName + ": " + qty);
            });

        } catch (Exception e) {
            System.out.println("✗ Ошибка: " + e.getMessage());
        }
    }

    private void checkLowStock() {
        System.out.print("Введите ID ресторана для проверки запасов: ");
        String restaurantId = scanner.nextLine();

        try {
            List<RestaurantInventoryService.ProductStockInfo> lowStockProducts =
                    service.checkLowStockForRestaurant(restaurantId, productCatalog);

            if (lowStockProducts.isEmpty()) {
                System.out.println("\n✓ Все запасы в норме!");
                return;
            }

            System.out.println("\n=== ПРОБЛЕМЫ С ЗАПАСАМИ ===");
            System.out.println("Продукты, требующие пополнения:");
            System.out.println("---------------------------------------------------------------");

            int criticalCount = 0;
            int lowCount = 0;
            int missingCount = 0;

            for (RestaurantInventoryService.ProductStockInfo info : lowStockProducts) {
                System.out.println(info);

                switch (info.getIssueType()) {
                    case "КРИТИЧЕСКИЙ":
                        criticalCount++;
                        break;
                    case "НИЗКИЙ":
                        lowCount++;
                        break;
                    case "ОТСУТСТВУЕТ":
                        missingCount++;
                        break;
                }
            }

            System.out.println("\n=== СТАТИСТИКА ===");
            System.out.println("Критических позиций: " + criticalCount);
            System.out.println("Низких запасов: " + lowCount);
            System.out.println("Отсутствующих продуктов: " + missingCount);
            System.out.println("Всего проблем: " + lowStockProducts.size());

        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private void searchProductByName() {
        System.out.print("Введите название продукта для поиска: ");
        String searchName = scanner.nextLine().toLowerCase();

        List<Product> foundProducts = new ArrayList<>();
        for (Product product : productCatalog.values()) {
            if (product.getName().toLowerCase().contains(searchName)) {
                foundProducts.add(product);
            }
        }

        if (foundProducts.isEmpty()) {
            System.out.println("Продукты не найдены");
            return;
        }

        System.out.println("\n=== РЕЗУЛЬТАТЫ ПОИСКА (" + foundProducts.size() + " найденных) ===");
        System.out.printf("%-8s %-20s %-15s %-12s %-15s%n",
                "ID", "Название", "Категория", "Цена", "Ед. изм.");
        System.out.println("----------------------------------------------------------------------");

        for (Product product : foundProducts) {
            System.out.printf("%-8s %-20s %-15s %-12.2f %-15s%n",
                    product.getId(),
                    product.getName(),
                    product.getCategory(),
                    product.getUnitPrice(),
                    product.getMinimumStock().getUnit()
            );
        }

        // Дополнительная информация о выбранном продукте
        System.out.print("\nВведите ID продукта для подробной информации (или Enter для выхода): ");
        String selectedId = scanner.nextLine();

        if (!selectedId.isEmpty()) {
            Product selected = productCatalog.get(selectedId);
            if (selected != null) {
                System.out.println("\n=== ПОДРОБНАЯ ИНФОРМАЦИЯ ===");
                System.out.println("Название: " + selected.getName());
                System.out.println("ID: " + selected.getId());
                System.out.println("Категория: " + selected.getCategory());
                System.out.println("Температура хранения: " + selected.getStorageTemperature().getDescription());
                System.out.println("Срок годности: " + selected.getShelfLifeDays() + " дней");
                System.out.println("Минимальный запас: " + selected.getMinimumStock());
                System.out.println("Оптимальный запас: " + selected.getOptimalStock());
                System.out.println("Критический уровень: " + selected.getCriticalStockLevel());
                System.out.println("Цена: " + selected.getUnitPrice() + " руб.");
            } else {
                System.out.println("Продукт с ID '" + selectedId + "' не найден");
            }
        }
    }

    private void addNewProductToSystem() {
        System.out.println("\n=== ДОБАВЛЕНИЕ НОВОГО ПРОДУКТА В СИСТЕМУ ===");

        System.out.print("Введите ID продукта: ");
        String id = scanner.nextLine();

        // Проверка id
        if (productCatalog.containsKey(id)) {
            System.out.println("✗ Ошибка: Продукт с ID '" + id + "' уже существует!");
            System.out.println("Существующий продукт: " + productCatalog.get(id).getName());
            return;
        }

        System.out.print("Введите название продукта: ");
        String name = scanner.nextLine();

        System.out.print("Введите категорию (Мясо, Овощи, Напитки и т.д.): ");
        String category = scanner.nextLine();

        System.out.println("\nТемпература хранения:");
        System.out.println("1. Замороженный (-18°C)");
        System.out.println("2. Охлажденный (4°C)");
        System.out.println("3. Комнатная температура (20°C)");
        System.out.print("Выберите вариант (1-3): ");
        int tempChoice = scanner.nextInt();
        scanner.nextLine();

        TemperatureMode storageTemperature;
        switch (tempChoice) {
            case 1:
                storageTemperature = TemperatureMode.FROZEN;
                break;
            case 2:
                storageTemperature = TemperatureMode.REFRIGERATED;
                break;
            case 3:
                storageTemperature = TemperatureMode.AMBIENT;
                break;
            default:
                System.out.println("Неверный выбор, устанавливается комнатная температура");
                storageTemperature = TemperatureMode.AMBIENT;
        }

        System.out.print("Введите срок годности (дней): ");
        int shelfLife = scanner.nextInt();

        System.out.print("Введите минимальный запас (количество): ");
        int minStock = scanner.nextInt();

        System.out.print("Единица измерения для запаса (кг, г, шт, л, мл): ");
        String unit = scanner.next();

        System.out.print("Введите оптимальный запас (количество, должно быть > минимального): ");
        int optStock = scanner.nextInt();

        System.out.print("Введите критический уровень (количество, должно быть < минимального): ");
        int critStock = scanner.nextInt();

        System.out.print("Введите цену за единицу: ");
        double price = scanner.nextDouble();
        scanner.nextLine();

        // проверка количество
        if (minStock >= optStock) {
            System.out.println("✗ Ошибка: Оптимальный запас должен быть больше минимального!");
            return;
        }

        if (critStock >= minStock) {
            System.out.println("✗ Ошибка: Критический уровень должен быть меньше минимального запаса!");
            return;
        }

        System.out.println("\n=== ПОДТВЕРЖДЕНИЕ ===");
        System.out.println("Создаем продукт: " + name);
        System.out.println("ID: " + id);
        System.out.println("Категория: " + category);
        System.out.println("Температура хранения: " + storageTemperature.getDescription());
        System.out.println("Срок годности: " + shelfLife + " дней");
        System.out.println("Минимальный запас: " + minStock + " " + unit);
        System.out.println("Оптимальный запас: " + optStock + " " + unit);
        System.out.println("Критический уровень: " + critStock + " " + unit);
        System.out.println("Цена: " + price + " руб.");

        System.out.print("\nПодтвердить создание? (да/нет): ");
        String confirm = scanner.nextLine();

        if (confirm.equalsIgnoreCase("да")) {
            try {
                // Создаем новый продукт
                Product newProduct = new Product(
                        id,
                        name,
                        category,
                        storageTemperature,
                        shelfLife,
                        new Quantity(minStock, unit),
                        new Quantity(optStock, unit),
                        new Quantity(critStock, unit),
                        price
                );

                // Добавляем в каталог
                productCatalog.put(id, newProduct);
                System.out.println("✓ Новый продукт '" + name + "' успешно добавлен в систему!");
                System.out.println("Примечание: Для добавления в конкретный ресторан используйте опцию 3");
            } catch (Exception e) {
                System.out.println("✗ Ошибка при создании продукта: " + e.getMessage());
            }
        } else {
            System.out.println("✗ Создание отменено");
        }
    }

    private void removeProductFromInventory() {
        // Показываем список ресторанов с нумерацией
        System.out.println("\n=== ВЫБОР РЕСТОРАНА ===");
        List<Restaurant> restaurantsList = service.getAllRestaurants();

        if (restaurantsList.isEmpty()) {
            System.out.println("Нет ресторанов в системе");
            return;
        }

        for (int i = 0; i < restaurantsList.size(); i++) {
            Restaurant r = restaurantsList.get(i);
            System.out.printf("%d. %-25s (ID: %-5s) Город: %-15s%n",
                    (i + 1), r.getName(), r.getId(), r.getCity());
        }

        System.out.print("\nВыберите номер ресторана (1-" + restaurantsList.size() + "): ");
        int restaurantChoice = scanner.nextInt();
        scanner.nextLine();

        if (restaurantChoice < 1 || restaurantChoice > restaurantsList.size()) {
            System.out.println("Неверный выбор!");
            return;
        }

        Restaurant selectedRestaurant = restaurantsList.get(restaurantChoice - 1);
        String restaurantId = selectedRestaurant.getId();

        System.out.println("\nВыбран ресторан: " + selectedRestaurant.getName());

        try {
            // Получаем текущий инвентарь ресторана
            Map<String, Quantity> inventory = service.getRestaurantInventory(restaurantId);

            if (inventory.isEmpty()) {
                System.out.println("Инвентарь ресторана '" + selectedRestaurant.getName() + "' пуст!");
                return;
            }

            System.out.println("\n=== ВЫБОР ПРОДУКТА ДЛЯ УДАЛЕНИЯ ===");
            System.out.println("Выберите продукт для удаления:");

            // Преобразуем Map в список для нумерации
            List<Map.Entry<String, Quantity>> productEntries = new ArrayList<>(inventory.entrySet());

            for (int i = 0; i < productEntries.size(); i++) {
                Map.Entry<String, Quantity> entry = productEntries.get(i);
                String productId = entry.getKey();
                Product product = productCatalog.get(productId);
                String productName = (product != null) ? product.getName() : productId;
                Quantity quantity = entry.getValue();

                System.out.printf("%d. %-25s (ID: %-5s) - Количество: %-10s%n",
                        (i + 1), productName, productId, quantity);
            }

            System.out.print("\nВыберите номер продукта (1-" + productEntries.size() + "): ");
            int productChoice = scanner.nextInt();
            scanner.nextLine();

            if (productChoice < 1 || productChoice > productEntries.size()) {
                System.out.println("Неверный выбор!");
                return;
            }

            Map.Entry<String, Quantity> selectedEntry = productEntries.get(productChoice - 1);
            String selectedProductId = selectedEntry.getKey();
            Product selectedProduct = productCatalog.get(selectedProductId);
            Quantity currentQuantity = selectedEntry.getValue();

            System.out.println("\n=== ПОДТВЕРЖДЕНИЕ УДАЛЕНИЯ ===");
            System.out.println("Ресторан: " + selectedRestaurant.getName());
            System.out.println("Продукт: " + (selectedProduct != null ? selectedProduct.getName() : selectedProductId));
            System.out.println("Текущее количество: " + currentQuantity);

            System.out.print("\nВведите количество для удаления: ");
            int quantityValue = scanner.nextInt();

            System.out.print("Введите единицу измерения (" + currentQuantity.getUnit() + "): ");
            String unit = scanner.next();
            scanner.nextLine();

            // Подтверждение
            System.out.print("\nПодтвердить удаление " + quantityValue + " " + unit +
                    " из инвентаря? (да/нет): ");
            String confirm = scanner.nextLine();

            if (!confirm.equalsIgnoreCase("да")) {
                System.out.println("Удаление отменено");
                return;
            }

            try {
                Quantity quantity = new Quantity(quantityValue, unit);
                service.removeProductFromInventory(restaurantId, selectedProductId, quantity);
                System.out.println("\n✓ ПРОДУКТ УСПЕШНО УДАЛЕН!");
                System.out.println("Осталось: " + currentQuantity.subtract(quantity));

            } catch (Exception e) {
                System.out.println("✗ Ошибка: " + e.getMessage());
            }

        } catch (Exception e) {
            System.out.println("✗ Ошибка: " + e.getMessage());
        }
    }
}