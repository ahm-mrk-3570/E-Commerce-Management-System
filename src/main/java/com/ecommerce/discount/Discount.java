package com.ecommerce.discount;

import com.ecommerce.exception.discount.InvalidDiscountException;
import com.ecommerce.util.Identifiable;

import java.io.IOException;
import java.io.ObjectOutputStream;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public abstract class Discount implements Serializable, Identifiable {
    private final UUID id;
    private String name;
    private String description;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private boolean active;
    private int usageLimit;
    private int usageCount = 0;
    private BigDecimal minimumPurchase;

    @Serial
    private static final long serialVersionUID = 13L;

    public Discount(String name, String description, LocalDateTime startDate, LocalDateTime endDate,
                    boolean active, int usageLimit) {
        Objects.requireNonNull(name, "Name must not be null");
        Objects.requireNonNull(startDate, "StartDate must not be null");
        Objects.requireNonNull(endDate, "EndDate must not be null");

        if (startDate.isAfter(endDate))
            throw new IllegalArgumentException("Start date must be before than End Date");

        if (usageLimit < 0)
            throw new IllegalArgumentException("Usage Limit must be greater oe equal to ZERO");

        if (name.isBlank())
            throw new IllegalArgumentException("Name must not be empty");

        this.id = UUID.randomUUID();
        this.name = name;
        this.description = description;
        this.startDate = startDate;
        this.endDate = endDate;
        this.active = active;
        this.usageLimit = usageLimit;
    }

    /* GETTERS */
    public UUID getId() {
        return id;
    }

    public synchronized String getName() {
        return name;
    }

    public synchronized String getDescription() {
        return description;
    }

    public synchronized LocalDateTime getStartDate() {
        return startDate;
    }

    public synchronized LocalDateTime getEndDate() {
        return endDate;
    }

    public synchronized boolean getActive() {
        return active;
    }

    public synchronized int getUsageLimit() {
        return usageLimit;
    }

    public synchronized int getUsageCount() {
        return usageCount;
    }

    public synchronized BigDecimal getMinimumPurchase() {
        return minimumPurchase;
    }
    /* GETTERS */

    /* METHODS */

    public synchronized void updateName(String name) {
        Objects.requireNonNull(name, "Name must not be null");
        if (name.isBlank()) throw new IllegalArgumentException("Name must not be empty");
        this.name = name;
    }

    public synchronized void updateDescription(String description) {
        if (description.isBlank()) throw new IllegalArgumentException("Description must not be empty");
        this.description = description;
    }

    public synchronized void updateActive(boolean active) {
        if (active == this.active)
            return;

        this.active = active;
    }

    public synchronized void increaseUsageLimit(int usageLimit) {
        if (usageLimit < 0)
            throw new IllegalArgumentException("Usage Limit must be greater or equal to ZERO");

        this.usageLimit = Math.addExact(this.usageLimit, usageLimit);
    }

    public synchronized void setMinimumPurchase(BigDecimal minimumPurchase) {
        Objects.requireNonNull(minimumPurchase, "Minimum Purchase must not be null");

        if (minimumPurchase.compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("Minimum Purchase must be greater than ZERO");

        this.minimumPurchase = minimumPurchase;
    }

    public synchronized void deleteMinimumPurchase() {
        this.minimumPurchase = null;
    }

    public synchronized void updateDate(LocalDateTime startDate, LocalDateTime endDate) {
        Objects.requireNonNull(startDate, "StartDate must not be null");
        Objects.requireNonNull(endDate, "EndDate must not be null");

        if (startDate.isAfter(endDate))
            throw new IllegalArgumentException("Start date must be before than End Date");

        this.startDate = startDate;
        this.endDate = endDate;
    }

    private synchronized void increaseUsageCount() {
        if (this.usageCount >= this.usageLimit)
            throw new IllegalArgumentException("Discount suspended");

        this.usageCount = Math.addExact(usageCount, 1);
    }

    public synchronized void decreaseUsageCount() {
        if (usageCount == 0)
            throw new InvalidDiscountException("usageCount must be greater than ZERO");
        this.usageCount--;
    }

    private synchronized boolean isValid() {
        return this.active && this.usageCount < this.usageLimit;
    }

    private synchronized boolean isValidTime() {
        LocalDateTime localDateTime = LocalDateTime.now();
        return !localDateTime.isBefore(this.startDate) && !localDateTime.isAfter(this.endDate);
    }

    public synchronized BigDecimal useDiscount(BigDecimal amount) {
        Objects.requireNonNull(amount, "Amount must not be null");
        if (amount.compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("Amount must be greater than ZERO");

        if (!isValid()) throw new InvalidDiscountException("Discount isn't possible");
        if (!isValidTime()) throw new InvalidDiscountException("Discount is not within its validity period");
        if (!(this.minimumPurchase == null)) {
            if (this.minimumPurchase.compareTo(amount) > 0)
                throw new IllegalArgumentException(
                        String.format("Minimum purchase amount required to use this discount is %s",
                                this.minimumPurchase));
        }

        BigDecimal discountAmount = this.calculateDiscount(amount);

        Objects.requireNonNull(discountAmount, "Discount must not be null");
        if (discountAmount.compareTo(BigDecimal.ZERO) < 0)
            throw new IllegalArgumentException("Discount amount must be greater than ZERO");

        if (discountAmount.compareTo(amount) > 0)
            throw new IllegalArgumentException("Discount amount cannot exceed order amount");

        this.increaseUsageCount();

        return amount.subtract(discountAmount);
    }
    /* METHODS */

    /* ABSTRACT METHODS */
    protected abstract BigDecimal calculateDiscount(BigDecimal amount);
    /* ABSTRACT METHODS */

    /* SERIALIZATION */
    @Serial
    private synchronized void writeObject(ObjectOutputStream out) throws IOException {
        out.defaultWriteObject();
    }
    /* SERIALIZATION */
}
