package com.ecommerce.repository;

import com.ecommerce.model.Cart;

import java.util.*;

public class CartRepositoryClass implements CartRepository {
    private final Map<UUID, Cart> carts = new HashMap<>();

    @Override
    public List<Cart> findByCustomerID(UUID customerID) {
        Objects.requireNonNull(customerID, "CustomerId must not be null");
        return carts
                .values()
                .stream()
                .filter(cart -> cart.getCustomerID().equals(customerID))
                .toList();
    }

    @Override
    public Cart save(Cart cart) {
        Objects.requireNonNull(cart, "Cart must not be null");
        carts.put(cart.getId(), cart);
        return cart;
    }

    @Override
    public Optional<Cart> findByID(UUID id) {
        Objects.requireNonNull(id, "Id must not be null");
        return Optional.ofNullable(carts.get(id));
    }

    @Override
    public List<Cart> findAll() {
        return carts
                .values()
                .stream()
                .toList();
    }

    @Override
    public void deleteById(UUID id) {
        Objects.requireNonNull(id, "Id must not be null");
        carts.remove(id);
    }
}
