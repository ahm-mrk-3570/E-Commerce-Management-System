package com.ecommerce.repository;

import com.ecommerce.model.Category;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CategoryRepository extends Repository<Category, UUID> {
    List<Category> findByName(String name);
}
