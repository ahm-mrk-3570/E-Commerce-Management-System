package com.ecommerce.repository;

import com.ecommerce.model.Cart;
import com.ecommerce.model.Category;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public interface CategoryRepository extends Repository<Category, UUID> {
    List<Category> findByName(String name);
    Map<UUID, Category> getDataSnapshot();
    void restoreData(Map<UUID, Category> data);
}
