package org.food.domain.repositories;

import org.food.domain.entities.*;
import java.util.*;

public interface ProductRepository {
    Product findById(String id);
    List<Product> findAll();
    List<Product> findByCategory(String category);
    void save(Product product);
    void delete(String id);
}
