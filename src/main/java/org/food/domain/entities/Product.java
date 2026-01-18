package org.food.domain.entities;

import org.food.domain.valueobjects.*;

public class Product extends BaseEntity {
    private String name;
    private String category;
    private TemperatureMode storageTemperature;
    private int shelfLifeDays;
    private Quantity minimumStock;
    private Quantity optimalStock;
    private Quantity criticalStockLevel;
    private double unitPrice;

    public Product(String id, String name, String category, TemperatureMode storageTemperature,
                   int shelfLifeDays, Quantity minimumStock, Quantity optimalStock,
                   Quantity criticalStockLevel, double unitPrice) {
        super(id);
        this.name = name;
        this.category = category;
        this.storageTemperature = storageTemperature;
        this.shelfLifeDays = shelfLifeDays;

        // ПРОВЕРКА ЛОГИКИ: критический < минимальный < оптимальный
        if (criticalStockLevel.getValue() >= minimumStock.getValue()) {
            throw new IllegalArgumentException(
                    "Критический уровень (" + criticalStockLevel +
                            ") должен быть МЕНЬШЕ минимального запаса (" + minimumStock + ")");
        }

        if (minimumStock.getValue() >= optimalStock.getValue()) {
            throw new IllegalArgumentException(
                    "Минимальный запас (" + minimumStock +
                            ") должен быть МЕНЬШЕ оптимального (" + optimalStock + ")");
        }

        // Проверяем единицы измерения
        if (!criticalStockLevel.getUnit().equals(minimumStock.getUnit()) ||
                !minimumStock.getUnit().equals(optimalStock.getUnit())) {
            throw new IllegalArgumentException(
                    "Все уровни запасов должны иметь одинаковые единицы измерения");
        }

        this.minimumStock = minimumStock;
        this.optimalStock = optimalStock;
        this.criticalStockLevel = criticalStockLevel;
        this.unitPrice = unitPrice;
    }

    // Геттеры
    public String getName() { return name; }
    public String getCategory() { return category; }
    public TemperatureMode getStorageTemperature() { return storageTemperature; }
    public int getShelfLifeDays() { return shelfLifeDays; }
    public Quantity getMinimumStock() { return minimumStock; }
    public Quantity getOptimalStock() { return optimalStock; }
    public Quantity getCriticalStockLevel() { return criticalStockLevel; }
    public double getUnitPrice() { return unitPrice; }

    // Бизнес-методы
    public void updateStockLevels(Quantity newMin, Quantity newOpt, Quantity newCrit) {
        // НОВАЯ ПРОВЕРКА: критический < минимальный < оптимальный
        if (newCrit.getValue() >= newMin.getValue()) {
            throw new IllegalArgumentException("Критический уровень должен быть меньше минимального");
        }
        if (newMin.getValue() >= newOpt.getValue()) {
            throw new IllegalArgumentException("Минимальный запас должен быть меньше оптимального");
        }

        this.minimumStock = newMin;
        this.optimalStock = newOpt;
        this.criticalStockLevel = newCrit;
        updateTimestamp();
    }

    public boolean isCriticalLevel(Quantity currentStock) {
        // Критический уровень - когда текущий запас РАВЕН или МЕНЬШЕ критического
        return currentStock.getValue() <= criticalStockLevel.getValue();
    }

    public boolean needsReordering(Quantity currentStock) {
        // Нужно пополнять, когда текущий запас РАВЕН или МЕНЬШЕ минимального
        return currentStock.getValue() <= minimumStock.getValue();
    }

    // Новый метод для проверки, нужно ли срочное пополнение
    public String getStockStatus(Quantity currentStock) {
        if (isCriticalLevel(currentStock)) {
            return "КРИТИЧЕСКИЙ";
        } else if (needsReordering(currentStock)) {
            return "НИЗКИЙ";
        } else if (currentStock.getValue() >= optimalStock.getValue()) {
            return "ОПТИМАЛЬНЫЙ";
        } else {
            return "НОРМАЛЬНЫЙ";
        }
    }
}