package com.ecommerce.model;

import java.math.BigDecimal;
import java.util.UUID;

public class CartItem {
    /* FIELDS */
    private final UUID id;
    private final Product product;
    private volatile int quantity;
    /* FIELDS */

    /* CONSTRUCTOR */
    public CartItem(Product product, int quantity) {
        if (product == null)
            this.returnNullException();

        this.id = UUID.randomUUID();
        this.product = product;

        if (quantity > 0)
            this.quantity = quantity;
        else
            throw new IllegalArgumentException("Quantity must be greater than ZERO");
    }
    /* CONSTRUCTOR */

    /* GETTERS */
    public UUID getId() {
        return id;
    }

    public Product getProduct() { return product; }

    public int getQuantity() { return quantity; }
    /* GETTERS */

    /* METHODS */
    public synchronized void increaseQuantity() {
        this.quantity = Math.addExact(this.quantity, 1);
    }

    public synchronized void increaseQuantity(int quantity) {
        if (quantity <= 0)
            this.returnNullException();
        this.quantity = Math.addExact(this.quantity, quantity);
    }

    public synchronized void decreaseQuantity() {
        if (this.quantity == 1)
            throw new IllegalArgumentException("Item quantity must be greater than ZERO");
        else
            this.quantity--;
    }

    public synchronized void decreaseQuantity(int quantity) {
        if (quantity <= 0)
            this.returnNullException();

        if (this.quantity == 1)
            throw new IllegalArgumentException("Item quantity must be greater than ZERO");
        else
            this.quantity -= quantity;
    }

    public BigDecimal getSubtotal() {
        BigDecimal productPrice = product.getPrice();
        return productPrice.multiply(BigDecimal.valueOf(quantity));
    }

    public void updateQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be greater than ZERO");
        }

        this.quantity = quantity;
    }

    private void returnNullException() {
        throw new NullPointerException("Null value is not a valid argument");
    }
    /* METHODS */
}
