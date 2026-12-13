package com.ecommerce.payment;

import com.ecommerce.model.enums.PaymentMethod;

import java.math.BigDecimal;
import java.util.UUID;

public class MockPaymentProcessor implements PaymentProcessor {
    private final boolean shouldSucceed;

    public MockPaymentProcessor(boolean shouldSucceed) {
        this.shouldSucceed = shouldSucceed;
    }

    @Override
    public PaymentResult process(UUID orderId, BigDecimal amount, PaymentMethod method) {
        return new PaymentResult(shouldSucceed, shouldSucceed ? "Payment is successful" : "Payment failed");
    }
}
