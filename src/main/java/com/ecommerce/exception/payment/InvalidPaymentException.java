package com.ecommerce.exception.payment;

import com.ecommerce.exception.base.BusinessException;

public class InvalidPaymentException extends BusinessException {
    public InvalidPaymentException(String message) {
        super(message);
    }

    public InvalidPaymentException(String message, Throwable cause) {
        super(message, cause);
    }
}
