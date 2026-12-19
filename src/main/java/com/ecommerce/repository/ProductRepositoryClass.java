package com.ecommerce.repository;

import com.ecommerce.model.Product;
import com.ecommerce.model.enums.ProductStatus;

import java.util.*;

public class ProductRepositoryClass implements ProductRepository {
    private final Map<UUID, Product> products = new HashMap<>();

    @Override
    public synchronized Map<UUID, Product> getDataSnapshot() {
        return Map.copyOf(products);
    }

    @Override
    public synchronized void restoreData(Map<UUID, Product> data) {
        Objects.requireNonNull(data, "Product data must not be null");

        if (data.values().stream().anyMatch(Objects::isNull)
                || data.keySet().stream().anyMatch(Objects::isNull))
            throw new IllegalArgumentException("Some data are null in this MAP");

        data.forEach((uuid, product) -> {
            if (!uuid.equals(product.getId()))
                throw new IllegalArgumentException("Data is broken");
        });

        products.clear();
        this.products.putAll(data);
    }

    @Override
    public synchronized Product saveIfNotExists(Product product) {
        Objects.requireNonNull(product, "Product must not be null");
        Optional<Product> existingProduct = this.findById(product.getId());

        if (existingProduct.isPresent())
            throw new IllegalArgumentException("This product is exist");

        return this.save(product);
    }

    @Override
    public List<Product> findByName(String name) {
        Map<UUID, Product> products = getDataSnapshot();
        return products
                .values()
                .stream()
                .filter(product -> product.getName().toLowerCase(Locale.ROOT).contains(name.toLowerCase(Locale.ROOT)))
                .toList();
    }

    @Override
    public List<Product> findByCategoryId(UUID categoryID) {
        Objects.requireNonNull(categoryID, "Category must not be null");
        Map<UUID, Product> products = getDataSnapshot();
        return products
                .values()
                .stream()
                .filter(product -> product.getCategory().getId().equals(categoryID))
                .toList();
    }

    @Override
    public List<Product> findByStatus(ProductStatus status) {
        Objects.requireNonNull(status, "Status must not be null");
        Map<UUID, Product> products = getDataSnapshot();
        return products
                .values()
                .stream()
                .filter(product -> product.getStatus() == status)
                .toList();
    }

    @Override
    public List<Product> findAvailableProducts() {
        Map<UUID, Product> products = getDataSnapshot();
        return products
                .values()
                .stream()
                .filter(Product::isAvailable)
                .toList();
    }

    @Override
    public synchronized Product save(Product product) {
        Objects.requireNonNull(product, "Product must not be null");
        products.put(product.getId(), product);
        return product;
    }

    @Override
    public synchronized Optional<Product> findById(UUID id) {
        return Optional.ofNullable(products.get(id));
    }

    @Override
    public List<Product> findAll() {
        Map<UUID, Product> products = getDataSnapshot();
        return products
                .values()
                .stream()
                .toList();
    }

    @Override
    public synchronized void deleteById(UUID productId) {
        Objects.requireNonNull(productId, "Product Id must not be null");
        products.remove(productId);
    }
}
