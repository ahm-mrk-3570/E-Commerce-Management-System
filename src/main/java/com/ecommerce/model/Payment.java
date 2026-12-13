package com.ecommerce.model;

import com.ecommerce.model.enums.PaymentMethod;
import com.ecommerce.model.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class Payment {
    /* FIELDS */
    private final UUID id;
    private final UUID orderId;
    private final BigDecimal amount;
    private final PaymentMethod method;
    private PaymentStatus status;
    private final UUID transactionId;
    private final LocalDateTime createdAt;
    /* FIELDS */

    /* CONSTRUCTOR */
    public Payment(Order order, BigDecimal amount, PaymentMethod method, UUID transactionId) {
        if (order == null || amount == null || method == null || transactionId == null)
            this.returnNullException();

        this.id = UUID.randomUUID();
        this.orderId = order.getId();
        if (amount.compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("amount must be greater than ZERO");
        this.amount = amount;
        this.method = method;
        this.status = PaymentStatus.PENDING;
        this.transactionId = transactionId;
        this.createdAt = LocalDateTime.now();
    }
    /* CONSTRUCTOR */

    /* GETTERS */
    public UUID getId() {
        return id;
    }

    public UUID getOrderId() {
        return orderId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public PaymentMethod getMethod() {
        return method;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public UUID getTransactionId() {
        return transactionId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    /* GETTERS */

    /* METHODS */
    public void updateStatus(PaymentStatus newStatus) {
        if (newStatus == null) {
            throw new IllegalArgumentException("Payment status cannot be null");
        }

        switch (this.status) {
            case PENDING -> {
                if (newStatus != PaymentStatus.SUCCESS &&
                        newStatus != PaymentStatus.FAILED) {
                    throw new IllegalArgumentException("Invalid payment status transition");
                }
            }

            case SUCCESS -> {
                if (newStatus != PaymentStatus.REFUNDED) {
                    throw new IllegalArgumentException("Invalid payment status transition");
                }
            }

            case FAILED, REFUNDED ->
                    throw new IllegalArgumentException("Payment status cannot be changed");
        }

        this.status = newStatus;
    }

    public boolean isSuccessful() {
        return this.status == PaymentStatus.SUCCESS;
    }

    private void returnNullException() {
        throw new NullPointerException("Null value is not a valid argument");
    }
    /* METHODS */
}
