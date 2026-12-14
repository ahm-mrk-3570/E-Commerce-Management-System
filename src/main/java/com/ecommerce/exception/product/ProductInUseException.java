package com.ecommerce.exception.product;

import com.ecommerce.exception.base.BusinessException;

public class ProductInUseException extends BusinessException {
    public ProductInUseException(String message) {
        super(message);
    }

    public ProductInUseException(String message, Throwable cause) {
        super(message, cause);
    }
}
