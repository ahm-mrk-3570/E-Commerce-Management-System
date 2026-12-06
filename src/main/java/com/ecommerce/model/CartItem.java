package com.ecommerce.model;

import java.math.BigDecimal;
import java.util.UUID;

public class CartItem {
    private UUID id;
    private Product product;
    private int quantity;

    public CartItem(Product product, int quantity) {
        this.id = UUID.randomUUID();
        this.product = product;

        if (quantity > 0)
            this.quantity = quantity;
        else
            throw new IllegalArgumentException("Quantity must be positive");
    }

    public UUID getId() {
        return id;
    }

    public Product getProduct() { return product; }

    public int getQuantity() { return quantity; }

    public synchronized void increaseQuantity() { this.quantity++; }

    public synchronized void decreaseQuantity() {
        if (this.quantity == 0)
            throw new IllegalArgumentException("Item quantity must be greater than ZERO");
        else
            this.quantity--;
    }

    public BigDecimal getSubtotal() {
        BigDecimal productPrice = product.getPrice();
        BigDecimal subtotal = productPrice.multiply(BigDecimal.valueOf(quantity));
        return subtotal;
    }

    public void updateQuantity(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("quantity must be equal to ZERO or greater than ZERO");
        }

        this.quantity = quantity;
    }
}
