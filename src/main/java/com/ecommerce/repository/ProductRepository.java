package com.ecommerce.repository;

import com.ecommerce.model.Cart;
import com.ecommerce.model.Product;
import com.ecommerce.model.enums.ProductStatus;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public interface ProductRepository extends Repository<Product, UUID> {
    List<Product> findByName(String name);
    List<Product> findByCategoryId(UUID categoryID);
    List<Product> findByStatus(ProductStatus status);
    List<Product> findAvailableProducts();
    Map<UUID, Product> getDataSnapshot();
    void restoreData(Map<UUID, Product> data);
    Product saveIfNotExists(Product product);
}
