package org.food.hexagonal;

import org.food.domain.aggregates.SupplyOrder;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

class InMemorySupplyAdapter implements SupplyOrderOutputPort {
    private Map<String, SupplyOrder> orders = new HashMap<>();
    private Map<String, String> suppliers = new HashMap<>();
    private Map<String, String> warehouses = new HashMap<>();

    public InMemorySupplyAdapter() {
        initializeTestData();
    }

    private void initializeTestData() {
        suppliers.put("SUP001", "Мясной комбинат №1");
        suppliers.put("SUP002", "Овощная ферма 'Свежий урожай'");
        suppliers.put("SUP003", "Молочный завод 'Бурёнка'");
        suppliers.put("SUP004", "Напитки 'АкваСтиль'");
        suppliers.put("SUP005", "Хлебозавод 'Свежий хлеб'");

        warehouses.put("WH001", "Центральный склад Москва");
        warehouses.put("WH002", "Северный склад СПб");
        warehouses.put("WH003", "Уральский склад Екатеринбург");
        warehouses.put("WH004", "Южный склад Казань");
    }

    @Override
    public void saveOrder(SupplyOrder order) {
        orders.put(order.getId(), order);
    }

    @Override
    public SupplyOrder loadOrder(String orderId) {
        return orders.get(orderId);
    }

    @Override
    public List<SupplyOrder> getAllOrders() {
        return new ArrayList<>(orders.values());
    }

    @Override
    public Map<String, String> getAllSuppliers() {
        return new HashMap<>(suppliers);
    }

    @Override
    public Map<String, String> getAllWarehouses() {
        return new HashMap<>(warehouses);
    }

    @Override
    public void notifySupplier(SupplyOrder order) {
        String supplierName = suppliers.getOrDefault(order.getSupplierId(), "Неизвестный поставщик");
        System.out.println("\n[УВЕДОМЛЕНИЕ ПОСТАВЩИКУ]");
        System.out.println("Поставщик: " + supplierName);
        System.out.println("Заказ #" + order.getId() + " отправлен");
        System.out.println("Сумма заказа: " + order.getOrderTotal() + " руб.");
        System.out.println("Статус: " + order.getStatus());
        System.out.println("----------------------------------");
    }

    public void displayOrderSummary() {
        if (orders.isEmpty()) {
            System.out.println("Нет созданных заказов");
            return;
        }

        System.out.println("\n=== СПИСОК ВСЕХ ЗАКАЗОВ ПОСТАВЩИКАМ ===");
        System.out.printf("%-15s %-12s %-20s %-15s %-10s %-12s%n",
                "ID заказа", "Поставщик", "Склад", "Дата создания", "Статус", "Сумма (руб)");
        System.out.println("------------------------------------------------------------------------------------------");

        for (SupplyOrder order : orders.values()) {
            String supplierName = suppliers.getOrDefault(order.getSupplierId(), "SUP" + order.getSupplierId());
            String warehouseName = warehouses.getOrDefault(order.getWarehouseId(), "WH" + order.getWarehouseId());

            System.out.printf("%-15s %-12s %-20s %-15s %-10s %-12.2f%n",
                    order.getId(),
                    supplierName,
                    warehouseName,
                    order.getOrderDate().toLocalDate(),
                    order.getStatus(),
                    order.getOrderTotal());
        }
        System.out.println("Всего заказов: " + orders.size());
    }
}