package com.ecommerce.exception.payment;

import com.ecommerce.exception.base.BusinessException;

public class PaymentFailedException extends BusinessException {
    public PaymentFailedException(String message) {
        super(message);
    }

    public PaymentFailedException(String message, Throwable cause) {
        super(message, cause);
    }
}
