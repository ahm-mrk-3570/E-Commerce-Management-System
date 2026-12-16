package com.ecommerce.serialization;

import com.ecommerce.discount.Discount;
import com.ecommerce.model.*;
import com.ecommerce.repository.*;

import java.io.Serial;
import java.io.Serializable;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public class ApplicationData implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final Map<UUID, Product> products;
    private final Map<UUID, User> users;
    private final Map<UUID, Cart> carts;
    private final Map<UUID, Category> categories;
    private final Map<UUID, Discount> discounts;
    private final Map<UUID, Order> orders;
    private final Map<UUID, Payment> payments;

    public ApplicationData(ProductRepository productRepository, UserRepository userRepository,
                           CartRepository cartRepository, CategoryRepository categoryRepository,
                           DiscountRepository discountRepository, OrderRepository orderRepository,
                           PaymentRepository paymentRepository) {
        Objects.requireNonNull(productRepository, "ProductRepository must not be null");
        Objects.requireNonNull(userRepository, "UserRepository must not be null");
        Objects.requireNonNull(cartRepository, "CartRepository must not be null");
        Objects.requireNonNull(categoryRepository, "CategoryRepository must not be null");
        Objects.requireNonNull(discountRepository, "DiscountRepository must not be null");
        Objects.requireNonNull(orderRepository, "OrderRepository must not be null");
        Objects.requireNonNull(paymentRepository, "PaymentRepository must not be null");

        this.products = productRepository.getDataSnapshot();
        this.users = userRepository.getDataSnapshot();
        this.carts = cartRepository.getDataSnapshot();
        this.categories = categoryRepository.getDataSnapshot();
        this.discounts = discountRepository.getDataSnapshot();
        this.orders = orderRepository.getDataSnapshot();
        this.payments = paymentRepository.getDataSnapshot();
    }

    public Map<UUID, Product> getProducts() {
        return products;
    }

    public Map<UUID, User> getUsers() {
        return users;
    }

    public Map<UUID, Cart> getCarts() {
        return carts;
    }

    public Map<UUID, Category> getCategories() {
        return categories;
    }

    public Map<UUID, Discount> getDiscounts() {
        return discounts;
    }

    public Map<UUID, Order> getOrders() {
        return orders;
    }

    public Map<UUID, Payment> getPayments() {
        return payments;
    }
}
