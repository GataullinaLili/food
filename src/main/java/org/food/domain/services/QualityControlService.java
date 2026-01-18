package org.food.domain.services;

import org.food.domain.aggregates.SupplyOrder;
import org.food.domain.entities.Product;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

// Служба контроля качества
public class QualityControlService {

    public QualityInspectionResult inspectDelivery(SupplyOrder order,
                                                   Map<String, Product> receivedProducts) {

        QualityInspectionResult result = new QualityInspectionResult(order.getId());

        order.getOrderLines().values().forEach(line -> {
            Product product = receivedProducts.get(line.getProductId());
            if (product != null) {
                // Проверка температуры хранения
                if (!checkTemperature(product)) {
                    result.addIssue(line.getProductId(),
                            "Нарушен температурный режим хранения");
                }

                // Проверка срока годности
                if (!checkExpiryDate(product)) {
                    result.addIssue(line.getProductId(),
                            "Срок годности истекает менее чем через 3 дня");
                }

                // Проверка количества
                if (line.getReceivedQuantity().getValue() < line.getQuantity().getValue() * 0.9) {
                    result.addIssue(line.getProductId(),
                            "Получено менее 90% от заказанного количества");
                }
            }
        });

        return result;
    }

    private boolean checkTemperature(Product product) {
        // Симуляция проверки температуры
        // В реальной системе здесь была бы логика проверки датчиков
        return true;
    }

    private boolean checkExpiryDate(Product product) {
        // Проверяем, что срок годности не истекает в ближайшие 3 дня
        // Это упрощенная логика
        return true;
    }

    public class QualityInspectionResult {
        private final String orderId;
        private final List<QualityIssue> issues;
        private boolean passed;

        public QualityInspectionResult(String orderId) {
            this.orderId = orderId;
            this.issues = new ArrayList<>();
            this.passed = true;
        }

        public void addIssue(String productId, String description) {
            issues.add(new QualityIssue(productId, description));
            passed = false;
        }

        // Геттеры
        public String getOrderId() { return orderId; }
        public List<QualityIssue> getIssues() { return issues; }
        public boolean isPassed() { return passed; }

        public class QualityIssue {
            private final String productId;
            private final String description;

            public QualityIssue(String productId, String description) {
                this.productId = productId;
                this.description = description;
            }

            public String getProductId() { return productId; }
            public String getDescription() { return description; }
        }
    }
}

