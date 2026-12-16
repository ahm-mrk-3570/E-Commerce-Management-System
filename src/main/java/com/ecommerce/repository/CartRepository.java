package com.ecommerce.repository;

import com.ecommerce.model.Cart;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public interface CartRepository extends Repository<Cart, UUID> {
    List<Cart> findByCustomerId(UUID customerID);
    Map<UUID, Cart> getDataSnapshot();
    void restoreData(Map<UUID, Cart> data);
}
