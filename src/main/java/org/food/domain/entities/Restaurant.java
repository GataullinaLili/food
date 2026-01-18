package org.food.domain.entities;

import org.food.domain.valueobjects.*;
import java.util.*;

public class Restaurant extends BaseEntity {
    private String name;
    private String address;
    private String city;
    private String phone;
    private final Map<String, Quantity> inventory; // productId -> quantity
    private final Set<String> menuItems; // dishIds

    public Restaurant(String id, String name, String address, String city, String phone) {
        super(id);
        this.name = name;
        this.address = address;
        this.city = city;
        this.phone = phone;
        this.inventory = new HashMap<>();
        this.menuItems = new HashSet<>();
    }

    // Геттеры
    public String getName() { return name; }
    public String getAddress() { return address; }
    public String getCity() { return city; }
    public String getPhone() { return phone; }
    public Map<String, Quantity> getInventory() { return new HashMap<>(inventory); }
    public Set<String> getMenuItems() { return new HashSet<>(menuItems); }

    // Бизнес-методы
    public void addToInventory(String productId, Quantity quantity) {
        Quantity current = inventory.getOrDefault(productId, new Quantity(0, quantity.getUnit()));
        inventory.put(productId, current.add(quantity));
        updateTimestamp();
    }

    public void removeFromInventory(String productId, Quantity quantity) {
        if (!inventory.containsKey(productId)) {
            throw new IllegalArgumentException("Продукт отсутствует в инвентаре");
        }

        Quantity current = inventory.get(productId);
        if (current.getValue() < quantity.getValue()) {
            throw new IllegalArgumentException("Недостаточно продукта в инвентаре");
        }

        inventory.put(productId, current.subtract(quantity));
        updateTimestamp();
    }

    public void addMenuItem(String dishId) {
        menuItems.add(dishId);
        updateTimestamp();
    }

    public void removeMenuItem(String dishId) {
        menuItems.remove(dishId);
        updateTimestamp();
    }

    public boolean hasSufficientIngredients(Dish dish, int quantity) {
        Map<String, Quantity> required = dish.getIngredients();

        for (Map.Entry<String, Quantity> entry : required.entrySet()) {
            String productId = entry.getKey();
            Quantity requiredQty = new Quantity(entry.getValue().getValue() * quantity,
                    entry.getValue().getUnit());

            if (!inventory.containsKey(productId) ||
                    inventory.get(productId).getValue() < requiredQty.getValue()) {
                return false;
            }
        }
        return true;
    }
}
