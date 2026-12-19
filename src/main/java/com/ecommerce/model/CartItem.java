package com.ecommerce.model;

import java.io.IOException;
import java.io.ObjectOutputStream;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

public class CartItem implements Serializable {
    @Serial
    private static final long serialVersionUID = 5L;

    /* FIELDS */
    private final UUID id;
    private final Product product;
    private int quantity;
    /* FIELDS */

    /* CONSTRUCTOR */
    public CartItem(Product product, int quantity) {
        Objects.requireNonNull(product, "Product must not be null");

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

    public synchronized int getQuantity() { return quantity; }
    /* GETTERS */

    /* METHODS */
    public synchronized void increaseQuantity() {
        this.quantity = Math.addExact(this.quantity, 1);
    }

    public synchronized void increaseQuantity(int quantity) {
        if (quantity <= 0)
            throw new IllegalArgumentException("Quantity must be greater than ZERO");
        this.quantity = Math.addExact(this.quantity, quantity);
    }

    public synchronized void decreaseQuantity() {
        if (this.quantity == 1)
            throw new IllegalArgumentException("Quantity must be greater than ZERO");
        else
            this.quantity--;
    }

    public synchronized void decreaseQuantity(int quantity) {
        if (quantity <= 0)
            throw new IllegalArgumentException("Quantity must be greater than ZERO");

        if (quantity >= this.quantity)
            throw new IllegalArgumentException("Item quantity must be greater than ZERO");
        else
            this.quantity -= quantity;
    }

    public synchronized BigDecimal getSubtotal() {
        BigDecimal productPrice = product.getPrice();
        return productPrice.multiply(BigDecimal.valueOf(quantity));
    }

    public synchronized void updateQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than ZERO");
        }

        this.quantity = quantity;
    }
    /* METHODS */

    /* SERIALIZATION */
    @Serial
    private synchronized void writeObject(ObjectOutputStream out) throws IOException {
        out.defaultWriteObject();
    }
    /* SERIALIZATION */
}
