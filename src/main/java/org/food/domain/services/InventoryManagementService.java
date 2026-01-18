package org.food.domain.services;

import org.food.domain.aggregates.*;
import org.food.domain.entities.*;
import org.food.domain.valueobjects.*;
import java.util.*;

// Служба управления запасами
public class InventoryManagementService {

    public SupplyOrder createSupplyOrderFromForecast(Forecast forecast,
                                                     Map<String, Double> currentStock,
                                                     Map<String, Double> productPrices,
                                                     String supplierId,
                                                     String warehouseId) {

        SupplyOrder order = new SupplyOrder(generateOrderId(), supplierId, warehouseId);

        forecast.getPredictedDemand().forEach((productId, predictedQty) -> {
            double currentQty = currentStock.getOrDefault(productId, 0.0);
            double neededQty = predictedQty - currentQty;

            if (neededQty > 0) {
                double unitPrice = productPrices.getOrDefault(productId, 0.0);
                Quantity quantity = new Quantity((int) Math.ceil(neededQty), "шт");
                order.addOrderLine(productId, quantity, unitPrice);
            }
        });

        return order;
    }

    public List<Product> checkExpiringProducts(Map<String, Product> products,
                                               Map<String, ExpiryDate> expiryDates,
                                               int daysThreshold) {

        return products.values().stream()
                .filter(product -> {
                    ExpiryDate expiry = expiryDates.get(product.getId());
                    return expiry != null && expiry.willExpireWithinDays(daysThreshold);
                })
                .toList();
    }

    public boolean shouldReorder(Product product, Quantity currentStock) {
        return product.needsReordering(currentStock) ||
                product.isCriticalLevel(currentStock);
    }

    private String generateOrderId() {
        return "ORD-" + System.currentTimeMillis() + "-" + (int)(Math.random() * 1000);
    }
}


