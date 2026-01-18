package org.food.domain.valueobjects;

public enum TemperatureMode {
    FROZEN("Замороженный", -18),
    REFRIGERATED("Охлажденный", 4),
    AMBIENT("Комнатная температура", 20);

    private final String description;
    private final int optimalTemperature;

    TemperatureMode(String description, int optimalTemperature) {
        this.description = description;
        this.optimalTemperature = optimalTemperature;
    }

    public String getDescription() {
        return description;
    }

    public int getOptimalTemperature() {
        return optimalTemperature;
    }
}
