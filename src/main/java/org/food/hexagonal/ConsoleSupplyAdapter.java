package org.food.hexagonal;

import org.food.domain.aggregates.*;
import org.food.domain.valueobjects.*;
import java.util.*;

class ConsoleSupplyAdapter implements SupplyOrderInputPort {
    private final SupplyOrderService service;

    public ConsoleSupplyAdapter(SupplyOrderService service) {
        this.service = service;
    }

    @Override
    public SupplyOrder createOrder(String supplierId, String warehouseId, Map<String, SupplyOrderService.OrderItem> items) {
        return service.createOrder(supplierId, warehouseId, items);
    }

    @Override
    public void confirmOrder(String orderId) {
        service.confirmOrder(orderId);
    }

    @Override
    public void receiveProduct(String orderId, String productId, Quantity quantity) {
        service.receiveProduct(orderId, productId, quantity);
    }

    @Override
    public SupplyOrder getOrder(String orderId) {
        return service.getOrder(orderId);
    }
}

