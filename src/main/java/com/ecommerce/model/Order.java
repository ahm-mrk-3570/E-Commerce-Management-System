package com.ecommerce.model;

import com.ecommerce.model.enums.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class Order {
    /* FIELDS */
    private final UUID id;
    private final UUID customerID;
    private final List<OrderItem> items;
    private OrderStatus status;
    private final BigDecimal totalAmount;
    private final Address shippingAddress;
    private final LocalDateTime createdAt;
    /* FIELDS */

    /* CONSTRUCTORS */
    public Order(Customer customer, List<OrderItem> items, Address shippingAddress) {
        if (customer == null || items == null || shippingAddress == null)
            this.returnNullException();

        this.id = UUID.randomUUID();
        this.customerID = customer.getId();
        if (items.isEmpty())
            throw new IllegalArgumentException("Order must contain at least one item");

        if (items.stream().anyMatch(Objects::isNull))
            throw new IllegalArgumentException("Order Items must not be Null");

        this.items = List.copyOf(items);
        this.status = OrderStatus.PENDING;
        this.totalAmount = items.stream().map(OrderItem::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        this.shippingAddress = shippingAddress;
        this.createdAt = LocalDateTime.now();
    }
    /* CONSTRUCTORS */

    /* GETTERS */
    public UUID getId() {
        return id;
    }

    public UUID getCustomerID() {
        return customerID;
    }

    public List<OrderItem> getItems() {
        return List.copyOf(items);
    }

    public OrderStatus getStatus() {
        return status;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public Address getShippingAddress() {
        return shippingAddress;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /* GETTERS */

    /* METHODS */
    public void levelUpStatus() {
        switch (this.status) {
            case OrderStatus.CANCELLED -> throw new IllegalArgumentException("You can't change Cancelled Status");
            case OrderStatus.DELIVERED -> throw new IllegalArgumentException("You can't change Delivered Status");
            case OrderStatus.SHIPPED -> throw new IllegalArgumentException("You can't change Shipped Status");
            case OrderStatus.PENDING -> this.status = OrderStatus.CONFIRMED;
            case OrderStatus.CONFIRMED -> this.status = OrderStatus.PROCESSING;
            case OrderStatus.PROCESSING -> this.status = OrderStatus.SHIPPED;
        }
    }

    public void cancel() {
        if (this.status == OrderStatus.DELIVERED ||
                this.status == OrderStatus.CONFIRMED ||
                this.status == OrderStatus.SHIPPED)
            throw new IllegalArgumentException("You can't cancel this Order");
        this.status = OrderStatus.CANCELLED;
    }

    public int getItemCount() {
        return items.size();
    }

    private void returnNullException() {
        throw new NullPointerException("Null value is not a valid argument");
    }
}
