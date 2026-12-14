package com.ecommerce.exception.user;

import com.ecommerce.exception.base.BusinessException;

public class UserIsNotCustomerException extends BusinessException {
    public UserIsNotCustomerException(String message) {
        super(message);
    }

    public UserIsNotCustomerException(String message, Throwable cause) {
        super(message, cause);
    }
}
