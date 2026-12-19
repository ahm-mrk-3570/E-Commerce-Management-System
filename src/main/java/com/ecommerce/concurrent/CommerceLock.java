package com.ecommerce.concurrent;

public class CommerceLock {
    private static final CommerceLock INSTANCE = new CommerceLock();

    private CommerceLock() {}

    public static CommerceLock getInstance() {
        return INSTANCE;
    }
}
