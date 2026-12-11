package com.ecommerce.service;

import com.ecommerce.model.Category;
import com.ecommerce.model.Product;
import com.ecommerce.repository.CategoryRepository;
import com.ecommerce.repository.ProductRepository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public CategoryService(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    /* METHODS */
    /* CREATE & GET CATEGORY METHODS */
    public Category createCategory(Category category) {
        Objects.requireNonNull(category, "Category must not be null");
        return categoryRepository.save(category);
    }

    public Optional<Category> getCategoryById(UUID id) {
        Objects.requireNonNull(id, "Id must not be null");
        return categoryRepository.findByID(id);
    }

    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    public List<Category> searchCategoriesByName(String name) {
        Objects.requireNonNull(name, "Name must not be null");
        if (name.isBlank()) throw new IllegalArgumentException("Name must not be empty");
        return categoryRepository.findByName(name);
    }
    /* CREATE & GET CATEGORY METHODS */

    /* EDIT CATEGORY METHODS */
    public void updateCategoryName(UUID categoryId, String name) {
        Objects.requireNonNull(categoryId, "CategoryId must not be null");
        Objects.requireNonNull(name, "Name must not be null");
        if (name.isBlank()) throw new IllegalArgumentException("Name must not be empty");
        Category category = categoryRepository.findByID(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));
        category.updateName(name);
    }

    public void updateCategoryDescription(UUID categoryId, String description) {
        Objects.requireNonNull(categoryId, "CategoryId must not be null");
        Objects.requireNonNull(description, "Description must not be null");
        if (description.isBlank()) throw new IllegalArgumentException("Description must not be empty");
        Category existingCategory = categoryRepository.findByID(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));
        existingCategory.updateDescription(description);
    }
    /* EDIT CATEGORY METHODS */

    /* DELETE METHODS */
    public void deleteCategory(UUID categoryId) {
        ProductService productService = new ProductService(this.productRepository);

        Objects.requireNonNull(categoryId, "Category ID must not be null");
        Optional<Category> existingCategory = categoryRepository.findByID(categoryId);

        if (existingCategory.isPresent()) {
            List<Product> categoryProducts = productService
                    .getAllProducts()
                    .stream()
                    .filter(product -> product.getCategory().getId().equals(existingCategory.get().getId()))
                    .toList();

            if (categoryProducts.isEmpty())
                categoryRepository.deleteById(categoryId);
            else throw new IllegalArgumentException("There are some products that They have this category");
        } else throw new IllegalArgumentException("Category Not Found");
    }
    /* DELETE METHODS */

    /* METHODS */
}
