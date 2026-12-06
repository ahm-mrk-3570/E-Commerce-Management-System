package com.ecommerce.repository;

import com.ecommerce.model.Category;

import java.util.Optional;
import java.util.UUID;

public interface CategoryRepository extends Repository<Category, UUID> {
    Optional<Category> findByName(String name);
}
