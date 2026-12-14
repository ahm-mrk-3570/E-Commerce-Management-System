package com.ecommerce.repository;

import com.ecommerce.discount.Discount;

import java.util.*;

public class DiscountRepositoryClass implements DiscountRepository {
    private final Map<UUID, Discount> discounts = new HashMap<>();

    @Override
    public List<Discount> findByName(String name) {
        Objects.requireNonNull(name, "Name must not be null");
        return discounts
                .values()
                .stream()
                .filter(discount -> discount.getName()
                        .toLowerCase(Locale.ROOT).contains(name.toLowerCase(Locale.ROOT)))
                .toList();
    }

    @Override
    public List<Discount> findByActive(boolean active) {
        return discounts
                .values()
                .stream()
                .filter(discount -> discount.getActive() == active)
                .toList();
    }

    @Override
    public Discount save(Discount discount) {
        Objects.requireNonNull(discount, "Discount must not be null");
        discounts.put(discount.getId(), discount);
        return discount;
    }

    @Override
    public Optional<Discount> findById(UUID discountId) {
        Objects.requireNonNull(discountId, "DiscountId must not be null");
        return Optional.ofNullable(discounts.get(discountId));
    }

    @Override
    public List<Discount> findAll() {
        return discounts
                .values()
                .stream()
                .toList();
    }

    @Override
    public void deleteById(UUID discountId) {
        Objects.requireNonNull(discountId, "DiscountId must not be null");
        discounts.remove(discountId);
    }
}
