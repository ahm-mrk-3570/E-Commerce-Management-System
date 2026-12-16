package com.ecommerce.model;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

public class OrderItem implements Serializable {
    @Serial
    private static final long serialVersionUID = 9L;

    /* FIELDS */
    private final UUID id = UUID.randomUUID();
    private final UUID productId;
    private final String productName;
    private final BigDecimal unitPrice;
    private final int quantity;
    /* FIELDS */

    /* CONSTRUCTOR */
    public OrderItem(Product product, int quantity) {
        Objects.requireNonNull(product, "Product must not be null");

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
    /* METHODS */
}
