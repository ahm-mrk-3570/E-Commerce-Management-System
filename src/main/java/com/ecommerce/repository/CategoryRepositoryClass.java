package com.ecommerce.repository;

import com.ecommerce.model.Category;
import com.ecommerce.model.Product;

import java.util.*;

public class CategoryRepositoryClass implements CategoryRepository {
    private final Map<UUID, Category> categories = new HashMap<>();

    @Override
    public synchronized Map<UUID, Category> getDataSnapshot() {
        return Map.copyOf(categories);
    }

    @Override
    public synchronized void restoreData(Map<UUID, Category> data) {
        Objects.requireNonNull(data, "Category data must not be null");

        if (data.values().stream().anyMatch(Objects::isNull)
                || data.keySet().stream().anyMatch(Objects::isNull))
            throw new IllegalArgumentException("Some data are null in this MAP");

        data.forEach((uuid, category) -> {
            if (!uuid.equals(category.getId()))
                throw new IllegalArgumentException("Data is broken");
        });

        categories.clear();
        this.categories.putAll(data);
    }

    @Override
    public List<Category> findByName(String name) {
        Objects.requireNonNull(name, "Name must not be null");
        if (name.isBlank()) throw new IllegalArgumentException("Name must not be empty");
        Map<UUID, Category> categories = getDataSnapshot();
        return categories
                .values()
                .stream()
                .filter(category ->
                        category.getName().toLowerCase(Locale.ROOT).contains(name.toLowerCase(Locale.ROOT)))
                .toList();
    }

    @Override
    public synchronized Category save(Category category) {
        Objects.requireNonNull(category, "Category must not be null");
        categories.put(category.getId(), category);
        return category;
    }

    @Override
    public synchronized Optional<Category> findById(UUID id) {
        Objects.requireNonNull(id, "Id must not be null");
        return Optional.ofNullable(categories.get(id));
    }

    @Override
    public List<Category> findAll() {
        Map<UUID, Category> categories = getDataSnapshot();
        return categories
                .values()
                .stream()
                .toList();
    }

    @Override
    public synchronized void deleteById(UUID id) {
        Objects.requireNonNull(id, "Id must not be null");
        categories.remove(id);
    }
}
