package com.ecommerce.service;

import com.ecommerce.exception.product.ProductInUseException;
import com.ecommerce.exception.product.ProductNotFoundException;
import com.ecommerce.model.*;
import com.ecommerce.model.enums.OrderStatus;
import com.ecommerce.model.enums.ProductStatus;
import com.ecommerce.repository.CartRepository;
import com.ecommerce.repository.OrderRepository;
import com.ecommerce.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.*;

public class ProductService {
    private final ProductRepository productRepository;
    private final CartRepository cartRepository;
    private final OrderRepository orderRepository;

    public ProductService(ProductRepository productRepository, CartRepository cartRepository, OrderRepository orderRepository) {
        this.productRepository = productRepository;
        this.cartRepository = cartRepository;
        this.orderRepository = orderRepository;
    }

    /* METHODS */

    /* CREATE & GET PRODUCTS METHODS */
    public Product createProduct(Product product) {
        Objects.requireNonNull(product, "Product must not be null");
        Optional<Product> existingProduct = productRepository.findById(product.getId());

        if (existingProduct.isPresent())
            throw new IllegalArgumentException("This product is exist");

        return productRepository.save(product);
    }

    public Optional<Product> getProductById(UUID productId) {
        Objects.requireNonNull(productId, "ProductId must be not null");
        return productRepository.findById(productId);
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public List<Product> searchProductsByName(String name) {
        Objects.requireNonNull(name, "Name must not be null");
        if (name.isBlank()) throw new IllegalArgumentException("Name must not be empty");

        return productRepository.findByName(name);
    }

    public List<Product> getProductsByCategory(UUID categoryId) {
        Objects.requireNonNull(categoryId, "CategoryId must not be null");
        return productRepository.findByCategoryId(categoryId);
    }

    public List<Product> getProductsByStatus(ProductStatus status) {
        Objects.requireNonNull(status, "Status must not be null");
        return productRepository.findByStatus(status);
    }

    public List<Product> getAvailableProducts() {
        return productRepository.findAvailableProducts();
    }
    /* CREATE & GET PRODUCTS METHODS */


    /* EDIT PRODUCTS METHODS */
    public void updateProductName(UUID productId,String name) {
        Objects.requireNonNull(productId, "ProductId must not be null");
        Objects.requireNonNull(name, "Name must not be null");
        if (name.isBlank()) throw new IllegalArgumentException("New Name must not be Empty");
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException("Product not found"));
        product.updateName(name);
    }

    public void updateProductPrice(UUID productId, BigDecimal newPrice) {
        Objects.requireNonNull(productId, "ProductId must not be null");
        Objects.requireNonNull(newPrice, "New Price must not be null");

        if (newPrice.compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("New Price must be greater than ZERO");

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException("Product not found"));
        product.updatePrice(newPrice);
    }

    public void updateProductStock(UUID productId, int newStock) {
        Objects.requireNonNull(productId, "ProductId must not be null");

        if (newStock < 0)
            throw new IllegalArgumentException("Product Stock must be greater than ZERO");

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException("Product not found"));
        product.updateStock(newStock);
    }

    public void increaseStock(UUID productId) {
        Objects.requireNonNull(productId, "ProductId must not be null");
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException("Product not found"));
        product.increaseStockCount();
    }

    public void increaseStock(UUID productId, int quantity) {
        Objects.requireNonNull(productId, "ProductId must not be null");
        if (quantity <= 0) throw new IllegalArgumentException("New Stock Quantity must be greater than ZERO");
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException("Product not found"));
        product.increaseStockCount(quantity);
    }

    public void decreaseStock(UUID productId) {
        Objects.requireNonNull(productId, "ProductId must not be null");
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException("Product not found"));
        product.decreaseStockCount();
    }

    public void decreaseStock(UUID productId, int quantity) {
        Objects.requireNonNull(productId, "ProductId must not be null");
        if (quantity <= 0) throw new IllegalArgumentException("New Stock Quantity must be greater than ZERO");
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException("Product not found"));
        product.decreaseStockCount(quantity);
    }
    /* EDIT PRODUCTS METHODS */


    /* STATE MANAGEMENT METHODS */
    public void activateProduct(UUID productId) {
        Objects.requireNonNull(productId, "ProductId must not be null");
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException("Product not found"));
        product.updateStatus(ProductStatus.ACTIVE);
    }

    public void deactivateProduct(UUID productId) {
        Objects.requireNonNull(productId, "ProductId must not be null");
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException("Product not found"));
        product.updateStatus(ProductStatus.INACTIVE);
    }

    public boolean isProductAvailable(UUID productId) {
        Objects.requireNonNull(productId, "ProductId must not be null");
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException("Product not found"));
        return product.isAvailable();
    }

    public boolean hasEnoughStock(UUID productId, int quantity) {
        Objects.requireNonNull(productId, "ProductId must not be null");

        if (quantity <= 0)
            throw new IllegalArgumentException("Quantity must be greater than ZERO");

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException("Product not found"));
        return product.getStock() >= quantity;
    }
    /* STATE MANAGEMENT METHODS */

    /* DELETE METHODS */
    public void deleteProduct(UUID productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException("Product not found"));

        List<Cart> carts = cartRepository.findAll();

        carts.forEach(cart -> cart.getItems().forEach(cartItem -> {
            if (cartItem.getProduct().getId().equals(productId))
                throw new ProductInUseException("This product can't be deleted");
        }));

        List<Order> ordersPending = orderRepository.findByStatus(OrderStatus.PENDING);
        List<Order> ordersCancelled = orderRepository.findByStatus(OrderStatus.CANCELLED);

        ordersPending.forEach(order -> order.getItems().forEach(orderItem -> {
            if (orderItem.getProductId().equals(productId))
                throw new ProductInUseException("This product can't be deleted");
        }));

        ordersCancelled.forEach(order -> order.getItems().forEach(orderItem -> {
            if (orderItem.getProductId().equals(productId))
                throw new ProductInUseException("This product can't be deleted");
        }));

        productRepository.deleteById(productId);
    }
    /* DELETE METHODS */

    /* METHODS */
}
