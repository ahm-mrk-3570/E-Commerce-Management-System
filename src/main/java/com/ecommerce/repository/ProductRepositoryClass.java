package com.ecommerce.repository;

import com.ecommerce.model.Product;
import com.ecommerce.model.enums.ProductStatus;

import java.util.*;

public class ProductRepositoryClass implements ProductRepository {
    private final Map<UUID, Product> products = new HashMap<>();

    @Override
    public Map<UUID, Product> getDataSnapshot() {
        return Map.copyOf(products);
    }

    @Override
    public void restoreData(Map<UUID, Product> data) {
        Objects.requireNonNull(data, "Product data must not be null");
        products.clear();
        this.products.putAll(data);
    }

    @Override
    public List<Product> findByName(String name) {
        return products
                .values()
                .stream()
                .filter(product -> product.getName().toLowerCase().contains(name.toLowerCase(Locale.ROOT)))
                .toList();
    }

    @Override
    public List<Product> findByCategoryId(UUID categoryID) {
        Objects.requireNonNull(categoryID, "Category must not be null");
        return products
                .values()
                .stream()
                .filter(product -> product.getCategory().getId().equals(categoryID))
                .toList();
    }

    @Override
    public List<Product> findByStatus(ProductStatus status) {
        Objects.requireNonNull(status, "Status must not be null");

        return products
                .values()
                .stream()
                .filter(product -> product.getStatus() == status)
                .toList();
    }

    @Override
    public List<Product> findAvailableProducts() {
        return products
                .values()
                .stream()
                .filter(Product::isAvailable)
                .toList();
    }

    @Override
    public Product save(Product product) {
        Objects.requireNonNull(product, "Product must not be null");
        products.put(product.getId(), product);
        return product;
    }

    @Override
    public Optional<Product> findById(UUID id) {
        return Optional.ofNullable(products.get(id));
    }

    @Override
    public List<Product> findAll() {
        return products
                .values()
                .stream()
                .toList();
    }

    @Override
    public void deleteById(UUID productId) {
        Objects.requireNonNull(productId, "Product Id must not be null");
        products.remove(productId);
    }
}
