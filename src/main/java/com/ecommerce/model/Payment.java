package com.ecommerce.model;

import com.ecommerce.exception.payment.InvalidPaymentException;
import com.ecommerce.model.enums.PaymentMethod;
import com.ecommerce.model.enums.PaymentStatus;
import com.ecommerce.util.Identifiable;

import java.io.IOException;
import java.io.ObjectOutputStream;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public class Payment implements Serializable, Identifiable {
    @Serial
    private static final long serialVersionUID = 10L;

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
        Objects.requireNonNull(order, "Order must not be null");
        Objects.requireNonNull(amount, "Amount must not be null");
        Objects.requireNonNull(method, "Method must not be null");
        Objects.requireNonNull(transactionId, "TransactionId must not be null");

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

    public synchronized PaymentStatus getStatus() {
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
    public synchronized void updateStatus(PaymentStatus newStatus) {
        Objects.requireNonNull(newStatus, "New Status must not be null");

        switch (this.status) {
            case PENDING -> {
                if (newStatus != PaymentStatus.SUCCESS &&
                        newStatus != PaymentStatus.FAILED) {
                    throw new InvalidPaymentException("Invalid payment status transition");
                }
            }

            case SUCCESS -> {
                if (newStatus != PaymentStatus.REFUNDED) {
                    throw new InvalidPaymentException("Invalid payment status transition");
                }
            }

            case FAILED, REFUNDED ->
                    throw new InvalidPaymentException("Payment status cannot be changed");
        }

        this.status = newStatus;
    }

    public synchronized boolean isSuccessful() {
        return this.status == PaymentStatus.SUCCESS;
    }
    /* METHODS */

    /* SERIALIZATION */
    @Serial
    private synchronized void writeObject(ObjectOutputStream out) throws IOException {
        out.defaultWriteObject();
    }
    /* SERIALIZATION */
}
