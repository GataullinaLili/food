package org.food.domain.aggregates;

import org.food.domain.valueobjects.OrderStatus;
import org.food.domain.valueobjects.Quantity;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

// Заказ поставщику
public class SupplyOrder {
    private final String id;
    private final String supplierId;
    private final String warehouseId;
    private final LocalDateTime orderDate;
    private OrderStatus status;
    private final Map<String, OrderLine> orderLines;
    private LocalDateTime expectedDeliveryDate;
    private String notes;

    // Внутренний класс для строк заказа
    public static class OrderLine {
        private final String productId;
        private final Quantity quantity;
        private final double unitPrice;
        private boolean isReceived;
        private Quantity receivedQuantity;

        public OrderLine(String productId, Quantity quantity, double unitPrice) {
            this.productId = productId;
            this.quantity = quantity;
            this.unitPrice = unitPrice;
            this.isReceived = false;
            this.receivedQuantity = new Quantity(0, quantity.getUnit());
        }

        public String getProductId() { return productId; }
        public Quantity getQuantity() { return quantity; }
        public double getUnitPrice() { return unitPrice; }
        public boolean isReceived() { return isReceived; }
        public Quantity getReceivedQuantity() { return receivedQuantity; }

        public void markReceived(Quantity receivedQty) {
            if (!receivedQty.getUnit().equals(quantity.getUnit())) {
                throw new IllegalArgumentException("Единицы измерения не совпадают");
            }
            if (receivedQty.getValue() > quantity.getValue()) {
                throw new IllegalArgumentException("Полученное количество превышает заказанное");
            }

            this.receivedQuantity = receivedQty;
            this.isReceived = receivedQty.getValue() > 0;
        }

        public double getLineTotal() {
            return quantity.getValue() * unitPrice;
        }
    }

    public SupplyOrder(String id, String supplierId, String warehouseId) {
        this.id = id;
        this.supplierId = supplierId;
        this.warehouseId = warehouseId;
        this.orderDate = LocalDateTime.now();
        this.status = OrderStatus.CREATED;
        this.orderLines = new HashMap<>();
    }

    public void addOrderLine(String productId, Quantity quantity, double unitPrice) {
        if (status != OrderStatus.CREATED) {
            throw new IllegalStateException("Можно добавлять позиции только в созданный заказ");
        }

        OrderLine line = new OrderLine(productId, quantity, unitPrice);
        orderLines.put(productId, line);
    }

    public void confirmOrder() {
        if (orderLines.isEmpty()) {
            throw new IllegalStateException("Нельзя подтвердить пустой заказ");
        }
        if (status != OrderStatus.CREATED) {
            throw new IllegalStateException("Заказ уже обработан");
        }

        this.status = OrderStatus.CONFIRMED;
    }

    public void markAsDelivered() {
        if (status != OrderStatus.CONFIRMED) {
            throw new IllegalStateException("Заказ должен быть подтвержден перед доставкой");
        }

        boolean allReceived = orderLines.values().stream()
                .allMatch(OrderLine::isReceived);

        if (!allReceived) {
            throw new IllegalStateException("Не все позиции получены");
        }

        this.status = OrderStatus.DELIVERED;
    }

    public void receiveProduct(String productId, Quantity receivedQuantity) {
        if (!orderLines.containsKey(productId)) {
            throw new IllegalArgumentException("Продукт не найден в заказе");
        }
        if (status != OrderStatus.CONFIRMED) {
            throw new IllegalStateException("Товары можно получать только для подтвержденного заказа");
        }

        OrderLine line = orderLines.get(productId);
        line.markReceived(receivedQuantity);
    }

    public String getId() { return id; }
    public String getSupplierId() { return supplierId; }
    public String getWarehouseId() { return warehouseId; }
    public LocalDateTime getOrderDate() { return orderDate; }
    public OrderStatus getStatus() { return status; }
    public Map<String, OrderLine> getOrderLines() { return new HashMap<>(orderLines); }
    public double getOrderTotal() {
        return orderLines.values().stream()
                .mapToDouble(OrderLine::getLineTotal)
                .sum();
    }
}

