package org.food.application;

import org.food.domain.entities.*;
import org.food.domain.repositories.*;
import org.food.domain.valueobjects.Quantity;
import java.util.*;

public class RestaurantInventoryService {
    private final RestaurantRepository repository;
    private ProductRepository productRepository;

    // Конструктор для обратной совместимости
    public RestaurantInventoryService(RestaurantRepository repository) {
        this.repository = repository;
        this.productRepository = null;
    }

    public RestaurantInventoryService(RestaurantRepository repository, ProductRepository productRepository) {
        this.repository = repository;
        this.productRepository = productRepository;
    }

    public Restaurant getRestaurant(String id) {
        Restaurant restaurant = repository.findById(id);
        if (restaurant == null) {
            throw new IllegalArgumentException("Ресторан не найден: " + id);
        }
        return restaurant;
    }

    public List<Restaurant> getAllRestaurants() {
        return repository.findAll();
    }

    public void addProductToInventory(String restaurantId, String productId, Quantity quantity) {
        Restaurant restaurant = getRestaurant(restaurantId);
        restaurant.addToInventory(productId, quantity);
        repository.save(restaurant);
    }

    public void removeProductFromInventory(String restaurantId, String productId, Quantity quantity) {
        Restaurant restaurant = getRestaurant(restaurantId);
        restaurant.removeFromInventory(productId, quantity);
        repository.save(restaurant);
    }

    public Map<String, Quantity> getRestaurantInventory(String restaurantId) {
        Restaurant restaurant = getRestaurant(restaurantId);
        return restaurant.getInventory();
    }

    public List<ProductStockInfo> checkLowStockForRestaurant(String restaurantId,
                                                             Map<String, Product> productCatalog) {
        Restaurant restaurant = getRestaurant(restaurantId);
        List<ProductStockInfo> stockInfo = new ArrayList<>();

        Map<String, Quantity> inventory = restaurant.getInventory();

        // Проверяем каждый продукт в инвентаре
        for (Map.Entry<String, Quantity> entry : inventory.entrySet()) {
            String productId = entry.getKey();
            Product product = productCatalog.get(productId);

            if (product != null) {
                Quantity currentStock = entry.getValue();
                String status = product.getStockStatus(currentStock);

                // Добавляем только если есть проблема
                if ("КРИТИЧЕСКИЙ".equals(status) || "НИЗКИЙ".equals(status)) {
                    stockInfo.add(new ProductStockInfo(
                            product,
                            currentStock,
                            product.getMinimumStock(),
                            product.getOptimalStock(),
                            product.getCriticalStockLevel(),
                            status
                    ));
                }
            }
        }

        // Проверяем продукты, которых вообще нет в инвентаре
        for (Map.Entry<String, Product> entry : productCatalog.entrySet()) {
            String productId = entry.getKey();
            Product product = entry.getValue();

            if (!inventory.containsKey(productId)) {
                // Отсутствующий продукт - считается критическим
                stockInfo.add(new ProductStockInfo(
                        product,
                        new Quantity(0, product.getMinimumStock().getUnit()),
                        product.getMinimumStock(),
                        product.getOptimalStock(),
                        product.getCriticalStockLevel(),
                        "ОТСУТСТВУЕТ"
                ));
            }
        }

        return stockInfo;
    }


    // DTO для информации о запасах продукта
    public static class ProductStockInfo {
        private final Product product;
        private final Quantity currentStock;
        private final Quantity minimumStock;
        private final Quantity optimalStock;
        private final Quantity criticalLevel;
        private final String issueType;

        public ProductStockInfo(Product product, Quantity currentStock,
                                Quantity minimumStock, Quantity optimalStock,
                                Quantity criticalLevel, String issueType) {
            this.product = product;
            this.currentStock = currentStock;
            this.minimumStock = minimumStock;
            this.optimalStock = optimalStock;
            this.criticalLevel = criticalLevel;
            this.issueType = issueType;
        }

        public Product getProduct() { return product; }
        public Quantity getCurrentStock() { return currentStock; }
        public Quantity getMinimumStock() { return minimumStock; }
        public Quantity getOptimalStock() { return optimalStock; }
        public Quantity getCriticalLevel() { return criticalLevel; }
        public String getIssueType() { return issueType; }

        // Обновим toString() в ProductStockInfo
        @Override
        public String toString() {
            String stockInfo;
            if (currentStock.getValue() == 0) {
                stockInfo = "ОТСУТСТВУЕТ";
            } else if (product.isCriticalLevel(currentStock)) {
                stockInfo = "КРИТИЧЕСКИЙ (" + currentStock + " из " + criticalLevel + ")";
            } else if (product.needsReordering(currentStock)) {
                stockInfo = "НИЗКИЙ (" + currentStock + " из " + minimumStock + ")";
            } else {
                stockInfo = "НОРМАЛЬНЫЙ (" + currentStock + " из " + optimalStock + ")";
            }

            return String.format("%-20s: %-35s | Мин: %-8s | Опт: %-8s | Крит: %-8s",
                    product.getName(), stockInfo, minimumStock, optimalStock, criticalLevel);
        }
    }
}