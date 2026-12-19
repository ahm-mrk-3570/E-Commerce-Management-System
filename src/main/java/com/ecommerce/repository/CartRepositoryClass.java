package com.ecommerce.repository;

import com.ecommerce.model.Cart;
import com.ecommerce.model.Product;

import java.util.*;

public class CartRepositoryClass implements CartRepository {
    private final Map<UUID, Cart> carts = new HashMap<>();

    @Override
    public synchronized Map<UUID, Cart> getDataSnapshot() {
        return Map.copyOf(carts);
    }

    @Override
    public synchronized void restoreData(Map<UUID, Cart> data) {
        Objects.requireNonNull(data, "Cart data must not be null");

        if (data.values().stream().anyMatch(Objects::isNull)
                || data.keySet().stream().anyMatch(Objects::isNull))
            throw new IllegalArgumentException("Some data are null in this MAP");

        data.forEach((uuid, cart) -> {
            if (!uuid.equals(cart.getId()))
                throw new IllegalArgumentException("Data is broken");
        });

        carts.clear();
        carts.putAll(data);
    }

    @Override
    public List<Cart> findByCustomerId(UUID customerID) {
        Objects.requireNonNull(customerID, "CustomerId must not be null");
        Map<UUID, Cart> carts = getDataSnapshot();
        return carts
                .values()
                .stream()
                .filter(cart -> cart.getCustomerID().equals(customerID))
                .toList();
    }

    @Override
    public synchronized Cart save(Cart cart) {
        Objects.requireNonNull(cart, "Cart must not be null");
        carts.put(cart.getId(), cart);
        return cart;
    }

    @Override
    public synchronized Optional<Cart> findById(UUID id) {
        Objects.requireNonNull(id, "Id must not be null");
        return Optional.ofNullable(carts.get(id));
    }

    @Override
    public List<Cart> findAll() {
        Map<UUID, Cart> carts = getDataSnapshot();
        return carts
                .values()
                .stream()
                .toList();
    }

    @Override
    public synchronized void deleteById(UUID id) {
        Objects.requireNonNull(id, "Id must not be null");
        carts.remove(id);
    }
}
