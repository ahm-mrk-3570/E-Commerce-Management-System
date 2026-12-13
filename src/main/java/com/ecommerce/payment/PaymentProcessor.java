package com.ecommerce.payment;

import com.ecommerce.model.enums.PaymentMethod;

import java.math.BigDecimal;
import java.util.UUID;

public interface PaymentProcessor {
    PaymentResult process(UUID orderId, BigDecimal amount, PaymentMethod method);
}
