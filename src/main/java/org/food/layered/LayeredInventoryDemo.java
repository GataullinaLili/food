package org.food.layered;

import org.food.TestDataInitializer;
import org.food.domain.entities.*;
import org.food.domain.valueobjects.*;
import org.food.infrastructure.*;
import org.food.application.*;
import org.food.presentation.*;
import java.util.*;

public class LayeredInventoryDemo {

    public static void runDemo(TestDataInitializer initializer) {
        System.out.println("Демонстрация слоистой архитектуры для управления инвентаризацией");
        System.out.println("Слои: Presentation -> Application -> Domain -> Infrastructure");

        // 1. ИНФРАСТРУКТУРНЫЙ СЛОЙ (самый нижний)
        InMemoryRestaurantRepository repository = new InMemoryRestaurantRepository();
        InMemoryProductRepository productRepository = new InMemoryProductRepository();

        // Загружаем тестовые данные
        for (Restaurant restaurant : initializer.getRestaurants()) {
            repository.save(restaurant);
        }

        for (Product product : initializer.getProducts()) {
            productRepository.save(product);
        }

        // 2. ДОМЕННЫЙ СЛОЙ (бизнес-логика)
        // Уже реализован в сущностях и агрегатах

        // 3. СЛОЙ ПРИЛОЖЕНИЯ (координация)
        RestaurantInventoryService inventoryService = new RestaurantInventoryService(repository, productRepository);

        System.out.println("\nТестируем операции инвентаризации:");

        // Тест 1: Проверка запасов
        if (!initializer.getRestaurants().isEmpty()) {
            Restaurant testRestaurant = initializer.getRestaurants().get(0);

            System.out.println("\n1. Проверка запасов ресторана: " + testRestaurant.getName());
            Map<String, Quantity> inventory = testRestaurant.getInventory();

            for (Map.Entry<String, Quantity> entry : inventory.entrySet()) {
                String productId = entry.getKey();
                Product product = initializer.getProductMap().get(productId);
                if (product != null) {
                    boolean needsReorder = product.needsReordering(entry.getValue());
                    boolean isCritical = product.isCriticalLevel(entry.getValue());

                    System.out.printf("  %-20s: %-10s | Пополнять: %-5s | Критично: %-5s%n",
                            product.getName(), entry.getValue(),
                            needsReorder ? "ДА" : "нет",
                            isCritical ? "ДА!" : "нет");
                }
            }

            // Тестируем проверку низких запасов
            System.out.println("\n2. Проверка низких запасов через сервис:");
            List<RestaurantInventoryService.ProductStockInfo> lowStock =
                    inventoryService.checkLowStockForRestaurant(testRestaurant.getId(), initializer.getProductMap());

            if (lowStock.isEmpty()) {
                System.out.println("✓ Все запасы в норме!");
            } else {
                System.out.println("Продукты, требующие пополнения:");
                lowStock.forEach(System.out::println);
            }
        }

        // Тест 3: Списание продуктов
        System.out.println("\n3. Тест списания продуктов:");
        if (!initializer.getRestaurants().isEmpty() && !initializer.getDishes().isEmpty()) {
            Restaurant restaurant = initializer.getRestaurants().get(0);
            Dish burger = initializer.getDishes().get(0); // Классический бургер

            System.out.println("Приготовление 5 порций: " + burger.getName());

            // Проверяем достаточно ли ингредиентов
            if (restaurant.hasSufficientIngredients(burger, 5)) {
                System.out.println("✓ Достаточно ингредиентов для приготовления");

                // Списание ингредиентов
                Map<String, Quantity> ingredients = burger.getIngredients();
                for (Map.Entry<String, Quantity> entry : ingredients.entrySet()) {
                    Quantity needed = new Quantity(entry.getValue().getValue() * 5,
                            entry.getValue().getUnit());
                    restaurant.removeFromInventory(entry.getKey(), needed);
                    System.out.println("  Списано: " + entry.getKey() + " - " + needed);
                }

                System.out.println("✓ Блюда успешно приготовлены!");
            } else {
                System.out.println("✗ Недостаточно ингредиентов!");
            }
        }

        // Тест 4: Пополнение запасов
        System.out.println("\n4. Тест пополнения запасов:");
        if (!initializer.getRestaurants().isEmpty()) {
            Restaurant restaurant = initializer.getRestaurants().get(0);

            // Добавляем говядину
            restaurant.addToInventory("P001", new Quantity(10, "кг"));
            System.out.println("✓ Добавлено 10 кг говядины");

            Quantity currentBeef = restaurant.getInventory().get("P001");
            System.out.println("Текущий запас говядины: " + currentBeef);
        }

        System.out.println("\n✓ Демонстрация завершена успешно!");
    }
}