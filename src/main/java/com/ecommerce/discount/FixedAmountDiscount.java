package com.ecommerce.discount;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

public class FixedAmountDiscount extends Discount {
    private final BigDecimal discountAmount;

    public FixedAmountDiscount(String name, String description, LocalDateTime startDate, LocalDateTime endDate, boolean active, int usageLimit, BigDecimal discountAmount) {
        super(name, description, startDate, endDate, active, usageLimit);

        Objects.requireNonNull(discountAmount, "Discount amount must not be null");

        if (discountAmount.compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("Discount amount must be greater than ZERO");

        this.discountAmount = discountAmount;
    }

    @Override
    protected BigDecimal calculateDiscount(BigDecimal amount) {
        if (this.discountAmount.compareTo(amount) > 0)
            throw new IllegalArgumentException("Discount amount must be less than amount");

        return discountAmount;
    }

    public BigDecimal getDiscountAmount() {
        return discountAmount;
    }
}
