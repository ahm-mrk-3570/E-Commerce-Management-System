package com.ecommerce.model;

import com.ecommerce.exception.product.InsufficientStockException;
import com.ecommerce.model.enums.ProductStatus;
import com.ecommerce.util.Identifiable;

import java.io.IOException;
import java.io.ObjectOutputStream;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

public class Product implements Serializable, Identifiable {
    @Serial
    private static final long serialVersionUID = 11L;

    /* FIELDS */
    private final UUID id;
    private String name;
    private String description;
    private BigDecimal price;
    private int stock;
    private final Category category;
    private ProductStatus status;
    /* FIELDS */

    /* CONSTRUCTOR */
    public Product(String name, String description, BigDecimal price, int stock,
                   Category category, ProductStatus status) {
        Objects.requireNonNull(name, "Name must not be null");
        Objects.requireNonNull(description, "Description must not be null");
        Objects.requireNonNull(price, "Price must not be null");
        Objects.requireNonNull(category, "Category must not be null");
        Objects.requireNonNull(status, "Status must not be null");

        /* Name Validation */
        if (name.isBlank())
            throw new IllegalArgumentException("Name must not be empty");
        /* Name Validation */

        /* Description Validation */
        if (description.isBlank())
            throw new IllegalArgumentException("Description must not be empty");
        /* Description Validation */

        /* Price Validation */
        if (price.compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("Price must be greater than ZERO");
        /* Price Validation */

        /* Stock Validation */
        if (stock < 0)
            throw new IllegalArgumentException("Stock must be greater or equal to ZERO");
        /* Stock Validation */

        this.id = UUID.randomUUID();
        this.name = name;
        this.description = description;
        this.price = price;
        this.stock = stock;
        this.category = category;
        this.status = status;
    }
    /* CONSTRUCTOR */

    /* GETTERS */
    public UUID getId() { return id; }

    public synchronized String getName() { return name; }

    public synchronized String getDescription() { return description; }

    public synchronized BigDecimal getPrice() { return price; }

    public synchronized int getStock() { return stock; }

    public Category getCategory() { return category; }

    public synchronized ProductStatus getStatus() { return status; }
    /* GETTERS */

    /* METHODS */
    public synchronized void updateName(String newName) {
        Objects.requireNonNull(newName, "Name must not be null");

        if (newName.isBlank())
            throw new IllegalArgumentException("New Name must not be Empty");

        this.name = newName;
    }

    public synchronized void updateDescription(String newDescription) {
        Objects.requireNonNull(newDescription, "Description must not be null");

        if (newDescription.isBlank())
            throw new IllegalArgumentException("New Description must not be Empty");

        this.description = newDescription;
    }

    public synchronized void updatePrice(BigDecimal price) {
        Objects.requireNonNull(price, "Price must not be null");

        if (price.compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("new price must be greater than ZERO");

        this.price = price;
    }

    public synchronized void updateStatus(ProductStatus status) {
        Objects.requireNonNull(status, "Status must not be null");

        if (this.status == status)
            throw new IllegalArgumentException(String.format("This product is %s", status));

        this.status = status;
    }

    public synchronized void updateStock(int count) {
        if (count < 0)
            throw new IllegalArgumentException("stock count must be ZERO or greater than ZERO");

        this.stock = count;
    }

    public synchronized void increaseStockCount() {
        this.stock = Math.addExact(this.stock, 1);
    }

    public synchronized void increaseStockCount(int quantity) {
        if (quantity <= 0)
            throw new IllegalArgumentException("New Stock Quantity must be greater than ZERO");

        this.stock = Math.addExact(this.stock, quantity);
    }

    public synchronized void decreaseStockCount() {
        if (this.stock <= 0)
            throw new InsufficientStockException("Product stock must be greater or equal to ZERO");
        else {
            this.stock--;
        }
    }

    public synchronized void decreaseStockCount(int quantity) {
        if (quantity <= 0)
            throw new IllegalArgumentException("New Stock Quantity must be greater than ZERO");

        if (this.stock < quantity)
            throw new InsufficientStockException("Insufficient stock");

        else {
            this.stock = Math.subtractExact(this.stock, quantity);
        }
    }

    public synchronized boolean isAvailable() {
        return this.stock > 0 && this.status == ProductStatus.ACTIVE;
    }
    /* METHODS */

    /* OVERRIDE METHODS */

    @Override
    public synchronized String toString() {
        return String.format(
                """
                {
                    Product Name: %s
                    Product Description: %s
                    Product Price: %s
                    Product Stock: %d
                    Product Status: %s
                    Product Category:
                        {
                            Category Name: %s
                            Category Description: %s
                        }
                }
                """,
                this.name, this.description, this.price, this.stock, this.status, this.category.getName(), this.category.getDescription()
        );
    }
    /* OVERRIDE METHODS */

    /* SERIALIZATION */
    @Serial
    private synchronized void writeObject(ObjectOutputStream out) throws IOException {
        out.defaultWriteObject();
    }
    /* SERIALIZATION */
}
