package com.ecommerce.exception.discount;

import com.ecommerce.exception.base.BusinessException;

public class InvalidDiscountException extends BusinessException {
    public InvalidDiscountException(String message) {
        super(message);
    }

    public InvalidDiscountException(String message, Throwable cause) {
        super(message, cause);
    }
}
