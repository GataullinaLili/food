package org.food.domain.aggregates;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

// Прогноз потребления
public class Forecast {
    private final String id;
    private final String restaurantId;
    private final LocalDate forecastDate;
    private final Map<String, Integer> predictedDemand; // productId -> quantity
    private final String forecastMethod;
    private double accuracy;
    private boolean isAdjusted;

    public Forecast(String id, String restaurantId, LocalDate forecastDate,
                    Map<String, Integer> predictedDemand, String forecastMethod) {
        this.id = id;
        this.restaurantId = restaurantId;
        this.forecastDate = forecastDate;
        this.predictedDemand = new HashMap<>(predictedDemand);
        this.forecastMethod = forecastMethod;
        this.accuracy = 0.0;
        this.isAdjusted = false;
    }

    public void adjustDemand(String productId, int adjustment) {
        if (!predictedDemand.containsKey(productId)) {
            throw new IllegalArgumentException("Продукт не найден в прогнозе");
        }

        int current = predictedDemand.get(productId);
        int newValue = current + adjustment;

        if (newValue < 0) {
            throw new IllegalArgumentException("Скорректированное значение не может быть отрицательным");
        }

        predictedDemand.put(productId, newValue);
        isAdjusted = true;
    }

    public void updateAccuracy(double newAccuracy) {
        if (newAccuracy < 0 || newAccuracy > 1) {
            throw new IllegalArgumentException("Точность должна быть в диапазоне 0-1");
        }
        this.accuracy = newAccuracy;
    }

    public String getId() { return id; }
    public String getRestaurantId() { return restaurantId; }
    public LocalDate getForecastDate() { return forecastDate; }
    public Map<String, Integer> getPredictedDemand() { return new HashMap<>(predictedDemand); }
    public String getForecastMethod() { return forecastMethod; }
    public double getAccuracy() { return accuracy; }
    public boolean isAdjusted() { return isAdjusted; }
}


