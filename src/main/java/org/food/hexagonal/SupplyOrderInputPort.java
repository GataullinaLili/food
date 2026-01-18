package org.food.hexagonal;

import org.food.domain.aggregates.SupplyOrder;
import org.food.domain.valueobjects.Quantity;

import java.util.Map;

interface SupplyOrderInputPort {
    SupplyOrder createOrder(String supplierId, String warehouseId, Map<String, SupplyOrderService.OrderItem> items);
    void confirmOrder(String orderId);
    void receiveProduct(String orderId, String productId, Quantity quantity);
    SupplyOrder getOrder(String orderId);
}

