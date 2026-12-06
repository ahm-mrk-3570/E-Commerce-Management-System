package com.ecommerce.model;

import com.ecommerce.model.enums.UserRole;

public class Admin extends User {
    public Admin() {
        super("admin", "1", "admin123456@gmail.com",
                "$1$O3JMY.Tw$AdLjQ/5jXF9.MTp3gHv/", UserRole.ADMIN);
    }
}
