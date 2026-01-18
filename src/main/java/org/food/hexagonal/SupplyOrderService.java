package org.food.hexagonal;

import org.food.domain.aggregates.SupplyOrder;
import org.food.domain.valueobjects.Quantity;

import java.util.Map;

class SupplyOrderService {
    private final SupplyOrderOutputPort outputPort;

    public SupplyOrderService(SupplyOrderOutputPort outputPort) {
        this.outputPort = outputPort;
    }

    public SupplyOrder createOrder(String supplierId, String warehouseId, Map<String, OrderItem> items) {
        SupplyOrder order = new SupplyOrder(generateOrderId(), supplierId, warehouseId);

        for (Map.Entry<String, OrderItem> entry : items.entrySet()) {
            OrderItem item = entry.getValue();
            order.addOrderLine(entry.getKey(), item.quantity, item.unitPrice);
        }

        outputPort.saveOrder(order);
        return order;
    }

    public void confirmOrder(String orderId) {
        SupplyOrder order = outputPort.loadOrder(orderId);
        if (order == null) {
            throw new IllegalArgumentException("Заказ не найден: " + orderId);
        }

        order.confirmOrder();
        outputPort.saveOrder(order);
        outputPort.notifySupplier(order);
    }

    public void receiveProduct(String orderId, String productId, Quantity quantity) {
        SupplyOrder order = outputPort.loadOrder(orderId);
        if (order == null) {
            throw new IllegalArgumentException("Заказ не найден: " + orderId);
        }

        order.receiveProduct(productId, quantity);
        outputPort.saveOrder(order);

        // Если все товары получены, отмечаем как доставленные
        boolean allReceived = order.getOrderLines().values().stream()
                .allMatch(SupplyOrder.OrderLine::isReceived);

        if (allReceived) {
            order.markAsDelivered();
            outputPort.saveOrder(order);
            System.out.println("Заказ #" + orderId + " полностью доставлен!");
        }
    }

    public SupplyOrder getOrder(String orderId) {
        return outputPort.loadOrder(orderId);
    }

    private String generateOrderId() {
        return "SO-" + System.currentTimeMillis() + "-" + (int)(Math.random() * 1000);
    }

    // DTO для упрощения передачи данных
    public static class OrderItem {
        public final Quantity quantity;
        public final double unitPrice;

        public OrderItem(Quantity quantity, double unitPrice) {
            this.quantity = quantity;
            this.unitPrice = unitPrice;
        }
    }
}

