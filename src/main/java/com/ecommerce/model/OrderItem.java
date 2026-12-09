package com.ecommerce.model;

import java.math.BigDecimal;
import java.util.UUID;

public class OrderItem {
    /* FIELDS */
    private final UUID id = UUID.randomUUID();
    private final UUID productId;
    private final String productName;
    private final BigDecimal unitPrice;
    private final int quantity;
    /* FIELDS */

    /* CONSTRUCTOR */
    public OrderItem(Product product, int quantity) {
        if (product == null)
            this.returnNullException();

        this.productId = product.getId();
        this.productName = product.getName();
        this.unitPrice = product.getPrice();

        if (quantity <= 0)
            throw new IllegalArgumentException("quantity must be greater than ZERO");
        this.quantity = quantity;
    }
    /* CONSTRUCTOR */

    /* GETTERS */
    public UUID getId() {
        return id;
    }

    public UUID getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }
    /* GETTERS */

    /* METHODS */
    public BigDecimal getSubtotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    private void returnNullException() {
        throw new NullPointerException("Null value is not a valid argument");
    }
    /* METHODS */
}
