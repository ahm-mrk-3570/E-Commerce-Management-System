package com.ecommerce.model;

import com.ecommerce.model.enums.ProductStatus;

import java.math.BigDecimal;
import java.util.UUID;

public class Product {
    /* FIELDS */
    private final UUID id;
    private final String name;
    private final String description;
    private BigDecimal price;
    private volatile int stock;
    private Category category;
    private ProductStatus status;
    /* FIELDS */

    /* CONSTRUCTOR */
    public Product(String name, String description, BigDecimal price,
                   int stock, Category category, ProductStatus status) {
        this.id = UUID.randomUUID();

        /* Name Validation */
        if (!name.isBlank())
            this.name = name;
        else
            throw new IllegalArgumentException("Name must be something");
        /* Name Validation */

        /* Description Validation */
        if (!description.isBlank())
            this.description = description;
        else
            throw new IllegalArgumentException("Description must be something");
        /* Description Validation */

        /* Price Validation */
        if (price.compareTo(BigDecimal.ZERO) > 0)
            this.price = price;
        else
            throw new IllegalArgumentException("Price must be positive");
        /* Price Validation */

        /* Stock Validation */
        if (stock >= 0)
            this.stock = stock;
        else
            throw new IllegalArgumentException("Stock must be positive");
        /* Stock Validation */

        /* Category Validation */
        if (category == null)
            this.returnNullException();
        else
            this.category = category;
        /* Category Validation */

        /* Status Validation */
        if (status == null)
            this.returnNullException();
        else
            this.status = status;
        /* Status Validation */
    }
    /* CONSTRUCTOR */


    /* GETTERS */
    public UUID getId() { return id; }

    public String getName() { return name; }

    public String getDescription() { return description; }

    public BigDecimal getPrice() { return price; }

    public int getStock() { return stock; }

    public Category getCategory() { return category; }

    public ProductStatus getStatus() { return status; }
    /* GETTERS */

    /* METHODS */
    public void updatePrice(BigDecimal price) {
        if (price.compareTo(null) == 0) {
            throw new NullPointerException("price argument must not be null");
        }

        if (price.compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("new price must be greater than ZERO");

        this.price = price;
    }

    public synchronized void updateStock(int count) {
        if (count < 0)
            throw new IllegalArgumentException("stock count must be ZERO or greater than ZERO");

        this.stock = count;
    }

    public synchronized void increaseStockCount() {
        this.stock++;
        System.out.println("Product stock increased successfully");
    }

    public synchronized void decreaseStockCount() {
        if (this.stock == 0)
            throw new IllegalArgumentException("Product stock must be greater than ZERO");
        else {
            this.stock--;
            System.out.println("Product stock decreased successfully");
        }

    }

    public void updateStatus(ProductStatus status) {
        if (status == null)
            throw new NullPointerException("Null value is not a valid argument");

        this.status = status;
    }

    public boolean isAvailable() {
        return this.stock > 0 && this.status == ProductStatus.ACTIVE;
    }

    private void returnNullException() {
        throw new NullPointerException("Null value is not a valid argument");
    }

    /* METHODS */
}
