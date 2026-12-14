package com.ecommerce.exception.discount;

import com.ecommerce.exception.base.ResourceNotFoundException;

public class DiscountNotFoundException extends ResourceNotFoundException {
    public DiscountNotFoundException(String message) {
        super(message);
    }

    public DiscountNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
