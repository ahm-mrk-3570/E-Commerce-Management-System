package com.ecommerce.payment;

import java.util.Objects;
import java.util.UUID;

public record PaymentResult(boolean isSuccess, String message, UUID transactionId) {
    public PaymentResult {
        Objects.requireNonNull(message, "message must not be null");
        Objects.requireNonNull(transactionId, "TransactionId must not be null");
    }

    public PaymentResult(boolean isSuccess, String message) {
        this(isSuccess, message, UUID.randomUUID());
    }

    public boolean isSuccess() {
        return isSuccess;
    }

    public String getMessage() {
        return message;
    }

    public UUID getTransactionId() {
        return transactionId;
    }
}