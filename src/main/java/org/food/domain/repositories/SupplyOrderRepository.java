package org.food.domain.repositories;

import org.food.domain.aggregates.*;
import org.food.domain.valueobjects.OrderStatus;

import java.util.*;

public interface SupplyOrderRepository {
    SupplyOrder findById(String id);
    List<SupplyOrder> findByStatus(OrderStatus status);
    List<SupplyOrder> findBySupplierId(String supplierId);
    void save(SupplyOrder order);
}

