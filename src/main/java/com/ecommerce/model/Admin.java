package com.ecommerce.model;

import com.ecommerce.model.enums.UserRole;

import java.io.Serial;
import java.io.Serializable;

public class Admin extends User implements Serializable {
    @Serial
    private static final long serialVersionUID = 3L;

    public Admin() {
        super("admin", "1", "admin123456@gmail.com",
                "$1$O3JMY.Tw$AdLjQ/5jXF9.MTp3gHv/", UserRole.ADMIN);
    }
}
