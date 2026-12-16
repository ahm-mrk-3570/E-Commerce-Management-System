package com.ecommerce.repository;

import com.ecommerce.model.Category;
import com.ecommerce.model.Product;

import java.util.*;

public class CategoryRepositoryClass implements CategoryRepository {
    private final Map<UUID, Category> categories = new HashMap<>();

    @Override
    public Map<UUID, Category> getDataSnapshot() {
        return Map.copyOf(categories);
    }

    @Override
    public void restoreData(Map<UUID, Category> data) {
        Objects.requireNonNull(data, "Category data must not be null");
        categories.clear();
        this.categories.putAll(data);
    }

    @Override
    public List<Category> findByName(String name) {
        Objects.requireNonNull(name, "Name must not be null");
        if (name.isBlank()) throw new IllegalArgumentException("Name must not be empty");
        return categories
                .values()
                .stream()
                .filter(category ->
                        category.getName().toLowerCase(Locale.ROOT).contains(name.toLowerCase(Locale.ROOT)))
                .toList();
    }

    @Override
    public Category save(Category category) {
        Objects.requireNonNull(category, "Category must not be null");
        categories.put(category.getId(), category);
        return category;
    }

    @Override
    public Optional<Category> findById(UUID id) {
        Objects.requireNonNull(id, "Id must not be null");
        return Optional.ofNullable(categories.get(id));
    }

    @Override
    public List<Category> findAll() {
        return categories
                .values()
                .stream()
                .toList();
    }

    @Override
    public void deleteById(UUID id) {
        Objects.requireNonNull(id, "Id must not be null");
        categories.remove(id);
    }
}
