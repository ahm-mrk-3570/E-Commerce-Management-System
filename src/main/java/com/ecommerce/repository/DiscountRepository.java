package com.ecommerce.repository;

import com.ecommerce.discount.Discount;
import com.ecommerce.model.Cart;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface DiscountRepository extends Repository<Discount, UUID> {
    List<Discount> findByName(String name);
    List<Discount> findByActive(boolean active);
    Map<UUID, Discount> getDataSnapshot();
    void restoreData(Map<UUID, Discount> data);
}
