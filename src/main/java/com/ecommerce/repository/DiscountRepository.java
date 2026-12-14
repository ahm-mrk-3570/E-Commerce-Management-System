package com.ecommerce.repository;

import com.ecommerce.discount.Discount;

import java.util.List;
import java.util.UUID;

public interface DiscountRepository extends Repository<Discount, UUID> {
    List<Discount> findByName(String name);
    List<Discount> findByActive(boolean active);
}
