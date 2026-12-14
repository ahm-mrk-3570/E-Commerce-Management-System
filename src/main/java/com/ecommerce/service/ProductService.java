package com.ecommerce.service;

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
        if (product == null)
            this.returnNullException();
        Optional<Product> existingProduct = productRepository.findById(product.getId());

        if (existingProduct.isPresent())
            throw new IllegalArgumentException("This product is exist");

        return productRepository.save(product);
    }

    public Optional<Product> getProductById(UUID id) {
        if (id == null)
            this.returnNullException();
        return productRepository.findById(id);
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
        if (categoryId == null)
            this.returnNullException();
        return productRepository.findByCategoryId(categoryId);
    }

    public List<Product> getProductsByStatus(ProductStatus status) {
        if (status == null)
            this.returnNullException();
        return productRepository.findByStatus(status);
    }

    public List<Product> getAvailableProducts() {
        return productRepository.findAvailableProducts();
    }
    /* CREATE & GET PRODUCTS METHODS */


    /* EDIT PRODUCTS METHODS */
    public void updateProductName(UUID productId,String name) {
        if (productId == null || name == null)
            this.returnNullException();

        if (name.isBlank())
            throw new IllegalArgumentException("New Name must not be Empty");

        Optional<Product> existingProduct = productRepository.findById(productId);
        if (existingProduct.isPresent()) {
            existingProduct.get().updateName(name);
        } else {
            throw new IllegalArgumentException("Product Not Found");
        }
    }

    public void updateProductPrice(UUID productId, BigDecimal newPrice) {
        if (productId == null || newPrice == null)
            this.returnNullException();

        if (newPrice.compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("New Price must be greater than ZERO");

        Optional<Product> existingProduct = productRepository.findById(productId);
        if (existingProduct.isPresent())
            existingProduct.get().updatePrice(newPrice);
        else
            throw new IllegalArgumentException("Product Not found");
    }

    public void updateProductStock(UUID productId, int newStock) {
        if (productId == null)
            this.returnNullException();

        if (newStock < 0)
            throw new IllegalArgumentException("Product Stock must be greater or equal to ZERO");

        Optional<Product> existingProduct = productRepository.findById(productId);
        if (existingProduct.isPresent())
            existingProduct.get().updateStock(newStock);
        else
            throw new IllegalArgumentException("Product Not found");
    }

    public void increaseStock(UUID productId) {
        if (productId == null)
            this.returnNullException();
        Optional<Product> existingProduct = productRepository.findById(productId);
        if (existingProduct.isPresent())
            existingProduct.get().increaseStockCount();
        else
            throw new IllegalArgumentException("Product Not Found");
    }

    public void increaseStock(UUID productId, int quantity) {
        if (productId == null)
            this.returnNullException();

        if (quantity <= 0)
            throw new IllegalArgumentException("New Stock Quantity must be greater than ZERO");

        Optional<Product> existingProduct = productRepository.findById(productId);
        if (existingProduct.isPresent())
            existingProduct.get().increaseStockCount(quantity);
        else
            throw new IllegalArgumentException("Product Not Found");
    }

    public void decreaseStock(UUID productId) {
        if (productId == null)
            this.returnNullException();
        Optional<Product> existingProduct = productRepository.findById(productId);
        if (existingProduct.isPresent())
            existingProduct.get().decreaseStockCount();
        else
            throw new IllegalArgumentException("Product Not Found");
    }

    public void decreaseStock(UUID productId, int quantity) {
        if (productId == null)
            this.returnNullException();

        if (quantity <= 0)
            throw new IllegalArgumentException("New Stock Quantity must be greater than ZERO");

        Optional<Product> existingProduct = productRepository.findById(productId);
        if (existingProduct.isPresent())
            existingProduct.get().decreaseStockCount(quantity);
        else
            throw new IllegalArgumentException("Product Not Found");
    }
    /* EDIT PRODUCTS METHODS */


    /* STATE MANAGEMENT METHODS */
    public void activateProduct(UUID productId) {
        if (productId == null)
            this.returnNullException();
        Optional<Product> existingProduct = productRepository.findById(productId);
        if (existingProduct.isPresent()) {
            existingProduct.get().updateStatus(ProductStatus.ACTIVE);
        } else
            throw new IllegalArgumentException("Product Not Found");
    }

    public void deactivateProduct(UUID productId) {
        if (productId == null)
            this.returnNullException();
        Optional<Product> existingProduct = productRepository.findById(productId);
        if (existingProduct.isPresent()) {
            existingProduct.get().updateStatus(ProductStatus.INACTIVE);
        } else
            throw new IllegalArgumentException("Product Not Found");
    }

    public boolean isProductAvailable(UUID productId) {
        if (productId == null)
            this.returnNullException();

        Optional<Product> existingProduct = productRepository.findById(productId);
        if (existingProduct.isEmpty())
            throw new IllegalArgumentException("Product Not Found");
        return existingProduct.get().isAvailable();
    }

    public boolean hasEnoughStock(UUID productId, int quantity) {
        if (productId == null)
            this.returnNullException();

        if (quantity <= 0)
            throw new IllegalArgumentException("Quantity must be greater than ZERO");

        Optional<Product> existingProduct = productRepository.findById(productId);
        if (existingProduct.isPresent())
            return existingProduct.get().getStock() >= quantity;
        else
            throw new IllegalArgumentException("Product Not found");
    }
    /* STATE MANAGEMENT METHODS */

    /* DELETE METHODS */
    public void deleteProduct(UUID productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));

        List<Cart> carts = cartRepository.findAll();

        carts.forEach(cart -> cart.getItems().forEach(cartItem -> {
            if (cartItem.getProduct().getId().equals(productId))
                throw new IllegalArgumentException("This product can't be deleted");
        }));

        List<Order> ordersPending = orderRepository.findByStatus(OrderStatus.PENDING);
        List<Order> ordersCancelled = orderRepository.findByStatus(OrderStatus.CANCELLED);

        ordersPending.forEach(order -> order.getItems().forEach(orderItem -> {
            if (orderItem.getProductId().equals(productId))
                throw new IllegalArgumentException("This product can't be deleted");
        }));

        ordersCancelled.forEach(order -> order.getItems().forEach(orderItem -> {
            if (orderItem.getProductId().equals(productId))
                throw new IllegalArgumentException("This product can't be deleted");
        }));

        productRepository.deleteById(productId);
    }
    /* DELETE METHODS */

    private void returnNullException() {
        throw new NullPointerException("Null value is not a valid argument");
    }
    /* METHODS */
}
