package com.ecommerce.discount;

import java.io.Serial;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Objects;

public class PercentageDiscount extends Discount {
    private final byte percentage;
    @Serial
    private static final long serialVersionUID = 15L;

    public PercentageDiscount(String name, String description, LocalDateTime startDate, LocalDateTime endDate, boolean active, int usageLimit, byte percentage) {
        super(name, description, startDate, endDate, active, usageLimit);

        if (percentage < 1 || percentage > 100)
            throw new IllegalArgumentException("Percentage must be between ONE and HUNDRED");

        this.percentage = percentage;
    }

    @Override
    protected synchronized BigDecimal calculateDiscount(BigDecimal amount) {
        Objects.requireNonNull(amount, "Amount must not be null");
        if (amount.compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("Amount must be greater than ZERO");

        return amount.multiply(BigDecimal.valueOf(percentage))
                .divide(BigDecimal.valueOf(100), 2,RoundingMode.HALF_UP);
    }

    public byte getPercentage() {
        return percentage;
    }
}
