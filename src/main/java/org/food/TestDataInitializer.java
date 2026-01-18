package org.food;

import org.food.domain.entities.*;
import org.food.domain.valueobjects.*;
import java.util.*;

public class TestDataInitializer {
    private List<Restaurant> restaurants = new ArrayList<>();
    private List<Product> products = new ArrayList<>();
    private List<Dish> dishes = new ArrayList<>();
    private Map<String, Restaurant> restaurantMap = new HashMap<>();
    private Map<String, Product> productMap = new HashMap<>();
    private Map<String, Dish> dishMap = new HashMap<>();

    public void initialize() {
        createProducts();
        createDishes();
        createRestaurants();
        setupRestaurantInventories();
    }

    private void createProducts() {
        // Основные продукты
        Product beef = new Product("P001", "Говядина", "Мясо", TemperatureMode.FROZEN,
                14, new Quantity(10, "кг"), new Quantity(20, "кг"),
                new Quantity(5, "кг"), 500.0);

        Product chicken = new Product("P002", "Курица", "Мясо", TemperatureMode.FROZEN,
                10, new Quantity(8, "кг"), new Quantity(15, "кг"),
                new Quantity(3, "кг"), 300.0);

        Product lettuce = new Product("P003", "Салат листовой", "Овощи", TemperatureMode.REFRIGERATED,
                5, new Quantity(3, "кг"), new Quantity(6, "кг"),
                new Quantity(1, "кг"), 150.0);

        Product tomato = new Product("P004", "Помидоры", "Овощи", TemperatureMode.REFRIGERATED,
                7, new Quantity(5, "кг"), new Quantity(10, "кг"),
                new Quantity(2, "кг"), 200.0);

        Product bun = new Product("P005", "Булочки для бургеров", "Хлеб", TemperatureMode.AMBIENT,
                3, new Quantity(20, "шт"), new Quantity(40, "шт"),
                new Quantity(10, "шт"), 50.0);

        Product cheese = new Product("P006", "Сыр чеддер", "Молочные", TemperatureMode.REFRIGERATED,
                14, new Quantity(2, "кг"), new Quantity(4, "кг"),
                new Quantity(1, "кг"), 400.0);  // Изменено с 0.5 на 1

        Product fries = new Product("P007", "Картофель фри", "Замороженные", TemperatureMode.FROZEN,
                30, new Quantity(5, "кг"), new Quantity(10, "кг"),
                new Quantity(2, "кг"), 100.0);

        Product coke = new Product("P008", "Кока-кола", "Напитки", TemperatureMode.AMBIENT,
                180, new Quantity(12, "л"), new Quantity(24, "л"),
                new Quantity(6, "л"), 80.0);

        products.addAll(Arrays.asList(beef, chicken, lettuce, tomato, bun, cheese, fries, coke));

        for (Product p : products) {
            productMap.put(p.getId(), p);
        }
    }

    private void createDishes() {
        // Классический бургер - приводим double к int через умножение
        Dish classicBurger = new Dish("D001", "Классический бургер",
                "Бургер с говяжьей котлетой, сыром и овощами", 299.0);
        classicBurger.addIngredient("P001", new Quantity(150, "г"));     // 0.15 кг = 150 г
        classicBurger.addIngredient("P005", new Quantity(1, "шт"));      // Булочка
        classicBurger.addIngredient("P006", new Quantity(30, "г"));      // 0.03 кг = 30 г
        classicBurger.addIngredient("P003", new Quantity(20, "г"));      // 0.02 кг = 20 г
        classicBurger.addIngredient("P004", new Quantity(30, "г"));      // 0.03 кг = 30 г

        // Чикенбургер
        Dish chickenBurger = new Dish("D002", "Чикенбургер",
                "Бургер с куриной котлетой и свежими овощами", 249.0);
        chickenBurger.addIngredient("P002", new Quantity(120, "г"));     // 0.12 кг = 120 г
        chickenBurger.addIngredient("P005", new Quantity(1, "шт"));      // Булочка
        chickenBurger.addIngredient("P003", new Quantity(20, "г"));      // 0.02 кг = 20 г
        chickenBurger.addIngredient("P004", new Quantity(30, "г"));      // 0.03 кг = 30 г

        // Картофель фри
        Dish frenchFries = new Dish("D003", "Картофель фри",
                "Хрустящий картофель фри с солью", 99.0);
        frenchFries.addIngredient("P007", new Quantity(150, "г"));       // 0.15 кг = 150 г

        // Напиток
        Dish cola = new Dish("D004", "Кока-кола 0.5л",
                "Освежающий напиток", 89.0);
        cola.addIngredient("P008", new Quantity(500, "мл"));             // 0.5 л = 500 мл

        // Комбо-обед
        Dish comboMeal = new Dish("D005", "Комбо-обед",
                "Классический бургер + картофель фри + напиток", 399.0);
        comboMeal.addIngredient("P001", new Quantity(150, "г"));         // Говядина
        comboMeal.addIngredient("P005", new Quantity(1, "шт"));          // Булочка
        comboMeal.addIngredient("P006", new Quantity(30, "г"));          // Сыр
        comboMeal.addIngredient("P003", new Quantity(20, "г"));          // Салат
        comboMeal.addIngredient("P004", new Quantity(30, "г"));          // Помидор
        comboMeal.addIngredient("P007", new Quantity(150, "г"));         // Картофель фри
        comboMeal.addIngredient("P008", new Quantity(500, "мл"));        // Кола

        dishes.addAll(Arrays.asList(classicBurger, chickenBurger, frenchFries, cola, comboMeal));

        for (Dish d : dishes) {
            dishMap.put(d.getId(), d);
        }
    }

    private void createRestaurants() {
        // Создаем несколько ресторанов в разных городах
        Restaurant moscow = new Restaurant("R001", "FastFood Москва Центр",
                "ул. Тверская, д. 10", "Москва", "+7 (495) 123-45-67");
        Restaurant spb = new Restaurant("R002", "FastFood СПб Невский",
                "Невский пр., д. 25", "Санкт-Петербург", "+7 (812) 987-65-43");
        Restaurant ekb = new Restaurant("R003", "FastFood Екатеринбург",
                "ул. Ленина, д. 50", "Екатеринбург", "+7 (343) 555-44-33");
        Restaurant kazan = new Restaurant("R004", "FastFood Казань",
                "ул. Баумана, д. 15", "Казань", "+7 (843) 777-88-99");

        restaurants.addAll(Arrays.asList(moscow, spb, ekb, kazan));

        for (Restaurant r : restaurants) {
            restaurantMap.put(r.getId(), r);
        }
    }

    private void setupRestaurantInventories() {
        // Наполняем инвентарь каждого ресторана
        for (Restaurant restaurant : restaurants) {
            // Добавляем продукты в инвентарь
            restaurant.addToInventory("P001", new Quantity(25, "кг")); // Говядина
            restaurant.addToInventory("P002", new Quantity(20, "кг")); // Курица
            restaurant.addToInventory("P003", new Quantity(10, "кг")); // Салат
            restaurant.addToInventory("P004", new Quantity(15, "кг")); // Помидоры
            restaurant.addToInventory("P005", new Quantity(100, "шт")); // Булочки
            restaurant.addToInventory("P006", new Quantity(8, "кг"));  // Сыр
            restaurant.addToInventory("P007", new Quantity(30, "кг")); // Картофель фри
            restaurant.addToInventory("P008", new Quantity(50, "л"));  // Кола

            // Добавляем блюда в меню
            for (Dish dish : dishes) {
                restaurant.addMenuItem(dish.getId());
            }
        }
    }

    // Геттеры
    public List<Restaurant> getRestaurants() { return new ArrayList<>(restaurants); }
    public List<Product> getProducts() { return new ArrayList<>(products); }
    public List<Dish> getDishes() { return new ArrayList<>(dishes); }
    public Map<String, Restaurant> getRestaurantMap() { return new HashMap<>(restaurantMap); }
    public Map<String, Product> getProductMap() { return new HashMap<>(productMap); }
    public Map<String, Dish> getDishMap() { return new HashMap<>(dishMap); }
    // Метод для поиска продукта по названию
    public Product findProductByName(String name) {
        return products.stream()
                .filter(p -> p.getName().toLowerCase().contains(name.toLowerCase()))
                .findFirst()
                .orElse(null);
    }

    // Метод для поиска ресторана по названию или городу
    public Restaurant findRestaurantByQuery(String query) {
        return restaurants.stream()
                .filter(r -> r.getName().toLowerCase().contains(query.toLowerCase()) ||
                        r.getCity().toLowerCase().contains(query.toLowerCase()))
                .findFirst()
                .orElse(null);
    }

}