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
    private final Category category;
    private ProductStatus status;
    /* FIELDS */

    /* CONSTRUCTOR */
    public Product(String name, String description, BigDecimal price, int stock, Category category) {
        this.id = UUID.randomUUID();

        if (name == null || description == null || price == null || category == null)
            this.returnNullException();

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
            throw new IllegalArgumentException("Price must be positive");
        /* Price Validation */

        /* Stock Validation */
        if (stock < 0)
            throw new IllegalArgumentException("Stock must be positive");
        /* Stock Validation */

        this.name = name;
        this.description = description;
        this.price = price;
        this.stock = stock;
        this.category = category;
        this.status = this.stock == 0 ? ProductStatus.INACTIVE : ProductStatus.ACTIVE;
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
    public synchronized void updatePrice(BigDecimal price) {
        if (price == null) {
            this.returnNullException();
        }

        if (price.compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("new price must be greater than ZERO");

        this.price = price;
    }

    public synchronized void updateStock(int count) {
        if (count < 0)
            throw new IllegalArgumentException("stock count must be ZERO or greater than ZERO");

        if (count == 0)
            this.status = ProductStatus.INACTIVE;

        this.stock = count;

        if (stock > 0)
            this.status = ProductStatus.ACTIVE;
    }

    public synchronized void increaseStockCount() {
        this.stock = Math.addExact(this.stock, 1);
        if (this.stock == 1)
            this.status = ProductStatus.ACTIVE;
        System.out.println("Product stock increased successfully");
    }

    public synchronized void decreaseStockCount() {
        if (this.stock == 0)
            throw new IllegalArgumentException("Product stock must be greater oe equal than ZERO");
        else {
            this.stock--;
            if (this.stock == 0)
                this.status = ProductStatus.INACTIVE;
            System.out.println("Product stock decreased successfully");
        }

    }

//    public void updateStatus(ProductStatus status) {
//        if (status == null)
//            throw new NullPointerException("Null value is not a valid argument");
//
//        this.status = status;
//    }

    public boolean isAvailable() {
        return this.stock > 0 && this.status == ProductStatus.ACTIVE;
    }

    private void returnNullException() {
        throw new NullPointerException("Null value is not a valid argument");
    }

    /* METHODS */
}
