package org.food.hexagonal;

import org.food.domain.aggregates.SupplyOrder;

import java.util.List;
import java.util.Map;

interface SupplyOrderOutputPort {
    void saveOrder(SupplyOrder order);
    SupplyOrder loadOrder(String orderId);
    void notifySupplier(SupplyOrder order);

    // ДОБАВЛЕНО: Метод для получения всех заказов
    List<SupplyOrder> getAllOrders();

    // ДОБАВЛЕНО: Методы для получения справочников
    Map<String, String> getAllSuppliers();
    Map<String, String> getAllWarehouses();
}

