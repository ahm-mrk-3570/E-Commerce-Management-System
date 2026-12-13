package com.ecommerce.payment;

import java.util.Objects;
import java.util.UUID;

public final class PaymentResult {
    private final boolean isSuccess;
    private final String message;
    private final UUID transactionId;

    public PaymentResult(boolean isSuccess, String message) {
        Objects.requireNonNull(message, "message must not be null");
        this.transactionId = UUID.randomUUID();
        this.isSuccess = isSuccess;
        this.message = message;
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
