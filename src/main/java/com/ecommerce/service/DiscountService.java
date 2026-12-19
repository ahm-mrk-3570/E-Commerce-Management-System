package com.ecommerce.service;

import com.ecommerce.concurrent.CommerceLock;
import com.ecommerce.discount.Discount;
import com.ecommerce.exception.base.BusinessException;
import com.ecommerce.exception.discount.DiscountNotFoundException;
import com.ecommerce.repository.DiscountRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public class DiscountService {
    private final DiscountRepository discountRepository;
    private final CommerceLock lock = CommerceLock.getInstance();

    public DiscountService(DiscountRepository discountRepository) {
        Objects.requireNonNull(discountRepository, "DiscountRepository must not be null");
        this.discountRepository = discountRepository;
    }

    /* METHODS */
    /* CREATE & GET DISCOUNT METHODS */
    public Discount createDiscount(Discount discount) {
        synchronized (lock) {
            Objects.requireNonNull(discount, "Discount must not be null");
            return discountRepository.save(discount);
        }
    }

    public Optional<Discount> getDiscountById(UUID discountId) {
        Objects.requireNonNull(discountId, "DiscountId must not be null");
        return discountRepository.findById(discountId);
    }

    public List<Discount> getAllDiscounts() {
        return discountRepository.findAll();
    }

    public List<Discount> getDiscountsByName(String name) {
        Objects.requireNonNull(name, "Name must not be null");
        if (name.isBlank()) throw new IllegalArgumentException("Name must not be empty");

        return discountRepository.findByName(name);
    }

    public List<Discount> getDiscountsByActive(boolean active) {
        return discountRepository.findByActive(active);
    }

    public BigDecimal applyDiscount(UUID discountId, BigDecimal amount) {
        synchronized (lock) {
            Objects.requireNonNull(discountId, "Discount Id must not be null");
            Objects.requireNonNull(amount, "amount must not be null");

            if (amount.compareTo(BigDecimal.ZERO) <= 0) throw new IllegalArgumentException("amount must be greater than ZERO");

            Discount discount = discountRepository.findById(discountId)
                    .orElseThrow(() -> new DiscountNotFoundException("Discount not found"));

            return discount.useDiscount(amount);
        }
    }
    /* CREATE & GET DISCOUNT METHODS */

    /* DELETE METHODS */
    public void deleteDiscount(UUID discountId) {
        synchronized (lock) {
            Objects.requireNonNull(discountId, "Discount Id must not be null");
            Discount discount = discountRepository.findById(discountId)
                    .orElseThrow(() -> new DiscountNotFoundException("Discount not found"));

            if (discount.getActive())
                throw new BusinessException("Discount can't be deleted");

            discountRepository.deleteById(discountId);
        }
    }
    /* DELETE METHODS */
    /* CREATE & GET DISCOUNT METHODS */
}
