package com.ecommerce.exception.user;

import com.ecommerce.exception.base.BusinessException;

public class UserExistException extends BusinessException {
    public UserExistException(String message) {
        super(message);
    }

    public UserExistException(String message, Throwable cause) {
        super(message, cause);
    }
}
