package org.food.domain.valueobjects;
import java.util.Objects;

public class Quantity {
    private final int value;
    private final String unit;

    public Quantity(int value, String unit) {
        if (value < 0) {
            throw new IllegalArgumentException("Количество не может быть отрицательным");
        }
        if (unit == null || unit.trim().isEmpty()) {
            throw new IllegalArgumentException("Единица измерения не может быть пустой");
        }
        this.value = value;
        this.unit = unit.trim().toLowerCase();
    }

    public int getValue() {
        return value;
    }

    public String getUnit() {
        return unit;
    }

    public Quantity add(Quantity other) {
        if (!this.unit.equals(other.unit)) {
            throw new IllegalArgumentException(
                    String.format("Нельзя складывать разные единицы измерения: %s и %s",
                            this.unit, other.unit)
            );
        }
        return new Quantity(this.value + other.value, this.unit);
    }

    public Quantity subtract(Quantity other) {
        if (!this.unit.equals(other.unit)) {
            throw new IllegalArgumentException(
                    String.format("Нельзя вычитать разные единицы измерения: %s и %s",
                            this.unit, other.unit)
            );
        }
        if (this.value < other.value) {
            throw new IllegalArgumentException(
                    String.format("Результат не может быть отрицательным: %d %s - %d %s",
                            this.value, this.unit, other.value, other.unit)
            );
        }
        return new Quantity(this.value - other.value, this.unit);
    }

    // Дополнительные проверки для целочисленности
    public boolean isValidForUnit() {
        switch (unit) {
            case "шт":
            case "штук":
            case "штука":
            case "ед":
            case "единица":
            case "порция":
            case "упаковка":
                return value >= 1; // Минимум 1 штука
            case "г":
            case "грамм":
            case "кг":
            case "килограмм":
            case "мл":
            case "миллилитр":
            case "л":
            case "литр":
                return value >= 0; // Может быть 0
            default:
                return true;
        }
    }

    // Метод для проверки совместимости единиц
    public boolean isCompatibleWith(Quantity other) {
        String[] weightUnits = {"г", "грамм", "кг", "килограмм"};
        String[] volumeUnits = {"мл", "миллилитр", "л", "литр"};
        String[] pieceUnits = {"шт", "штук", "штука", "ед", "единица", "порция", "упаковка"};

        return isInSameGroup(this.unit, other.unit, weightUnits) ||
                isInSameGroup(this.unit, other.unit, volumeUnits) ||
                isInSameGroup(this.unit, other.unit, pieceUnits) ||
                this.unit.equals(other.unit);
    }

    private boolean isInSameGroup(String unit1, String unit2, String[] group) {
        boolean inGroup1 = false;
        boolean inGroup2 = false;

        for (String u : group) {
            if (u.equals(unit1)) inGroup1 = true;
            if (u.equals(unit2)) inGroup2 = true;
        }

        return inGroup1 && inGroup2;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Quantity quantity = (Quantity) o;
        return value == quantity.value &&
                unit.equals(quantity.unit);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value, unit);
    }

    @Override
    public String toString() {
        return value + " " + unit;
    }

    // Статические фабричные методы для удобства
    public static Quantity pieces(int count) {
        return new Quantity(count, "шт");
    }

    public static Quantity grams(int grams) {
        return new Quantity(grams, "г");
    }

    public static Quantity kilograms(int kg) {
        return new Quantity(kg, "кг");
    }

    public static Quantity milliliters(int ml) {
        return new Quantity(ml, "мл");
    }

    public static Quantity liters(int l) {
        return new Quantity(l, "л");
    }
}