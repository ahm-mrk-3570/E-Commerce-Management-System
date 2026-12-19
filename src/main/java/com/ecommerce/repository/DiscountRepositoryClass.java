package com.ecommerce.repository;

import com.ecommerce.discount.Discount;
import com.ecommerce.model.Product;

import java.util.*;

public class DiscountRepositoryClass implements DiscountRepository {
    private final Map<UUID, Discount> discounts = new HashMap<>();

    @Override
    public synchronized Map<UUID, Discount> getDataSnapshot() {
        return Map.copyOf(discounts);
    }

    @Override
    public synchronized void restoreData(Map<UUID, Discount> data) {
        Objects.requireNonNull(data, "Discount data must not be null");

        if (data.values().stream().anyMatch(Objects::isNull)
                || data.keySet().stream().anyMatch(Objects::isNull))
            throw new IllegalArgumentException("Some data are null in this MAP");

        data.forEach((uuid, discount) -> {
            if (!uuid.equals(discount.getId()))
                throw new IllegalArgumentException("Data is broken");
        });

        discounts.clear();
        this.discounts.putAll(data);
    }

    @Override
    public List<Discount> findByName(String name) {
        Objects.requireNonNull(name, "Name must not be null");
        Map<UUID, Discount> discounts = getDataSnapshot();
        return discounts
                .values()
                .stream()
                .filter(discount -> discount.getName()
                        .toLowerCase(Locale.ROOT).contains(name.toLowerCase(Locale.ROOT)))
                .toList();
    }

    @Override
    public List<Discount> findByActive(boolean active) {
        Map<UUID, Discount> discounts = getDataSnapshot();
        return discounts
                .values()
                .stream()
                .filter(discount -> discount.getActive() == active)
                .toList();
    }

    @Override
    public synchronized Discount save(Discount discount) {
        Objects.requireNonNull(discount, "Discount must not be null");
        discounts.put(discount.getId(), discount);
        return discount;
    }

    @Override
    public synchronized Optional<Discount> findById(UUID discountId) {
        Objects.requireNonNull(discountId, "DiscountId must not be null");
        return Optional.ofNullable(discounts.get(discountId));
    }

    @Override
    public List<Discount> findAll() {
        Map<UUID, Discount> discounts = getDataSnapshot();
        return discounts
                .values()
                .stream()
                .toList();
    }

    @Override
    public synchronized void deleteById(UUID discountId) {
        Objects.requireNonNull(discountId, "DiscountId must not be null");
        discounts.remove(discountId);
    }
}
