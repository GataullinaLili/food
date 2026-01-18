package org.food.infrastructure;

import org.food.domain.repositories.ProductRepository;
import org.food.domain.entities.Product;
import java.util.*;

public class InMemoryProductRepository implements ProductRepository {
    private final Map<String, Product> products = new HashMap<>();

    @Override
    public Product findById(String id) {
        return products.get(id);
    }

    @Override
    public List<Product> findAll() {
        return new ArrayList<>(products.values());
    }

    @Override
    public List<Product> findByCategory(String category) {
        return products.values().stream()
                .filter(p -> p.getCategory().equalsIgnoreCase(category))
                .toList();
    }

    @Override
    public void save(Product product) {
        // Проверяем, не существует ли уже продукт с таким ID
        if (products.containsKey(product.getId())) {
            throw new IllegalArgumentException(
                    "Продукт с ID '" + product.getId() + "' уже существует!"
            );
        }
        products.put(product.getId(), product);
    }

    @Override
    public void delete(String id) {
        products.remove(id);
    }

    // Метод для инициализации тестовыми данными
    public void initializeWithTestData(List<Product> testProducts) {
        for (Product product : testProducts) {
            if (!products.containsKey(product.getId())) {
                products.put(product.getId(), product);
            } else {
                System.out.println("Предупреждение: Продукт с ID '" + product.getId() +
                        "' уже существует, пропускаем...");
            }
        }
    }

    // Метод для проверки существования продукта
    public boolean exists(String id) {
        return products.containsKey(id);
    }
}