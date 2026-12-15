package com.ecommerce.exception.product;

import com.ecommerce.exception.base.BusinessException;

public class ProductUnavailableException extends BusinessException {
    public ProductUnavailableException(String message) {
        super(message);
    }

    public ProductUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
