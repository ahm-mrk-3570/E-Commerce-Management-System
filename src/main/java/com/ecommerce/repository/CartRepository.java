package com.ecommerce.repository;

import com.ecommerce.model.Cart;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CartRepository extends Repository<Cart, UUID> {
    List<Cart> findByCustomerID(UUID customerID);
}
