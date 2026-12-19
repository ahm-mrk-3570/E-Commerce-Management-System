package com.ecommerce.model;

import com.ecommerce.discount.Discount;
import com.ecommerce.exception.order.InvalidOrderStatusException;
import com.ecommerce.model.enums.OrderStatus;
import com.ecommerce.util.Identifiable;

import java.io.IOException;
import java.io.ObjectOutputStream;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class Order implements Serializable, Identifiable {
    @Serial
    private static final long serialVersionUID = 8L;

    /* FIELDS */
    private final UUID id;
    private final UUID customerID;
    private final List<OrderItem> items;
    private OrderStatus status;
    private final BigDecimal totalAmount;
    private final Address shippingAddress;
    private final LocalDateTime createdAt;

    private final UUID discountId;
    private final String discountName;
    private final BigDecimal discountAmount;
    private final BigDecimal totalBeforeDiscount;
    /* FIELDS */

    /* CONSTRUCTORS */
    public Order(Customer customer, List<OrderItem> items, Address shippingAddress, Discount discount, BigDecimal discountAmount) {
        Objects.requireNonNull(customer, "Customer must not be null");
        Objects.requireNonNull(items, "Order Items must not be null");
        Objects.requireNonNull(shippingAddress, "Shipping Address must not be null");

        if (items.isEmpty()) throw new IllegalArgumentException("Order must contain at least one item");
        if (items.stream().anyMatch(Objects::isNull)) throw new IllegalArgumentException("Order Items must not be Null");

        this.id = UUID.randomUUID();
        this.customerID = customer.getId();
        this.items = List.copyOf(items);
        this.status = OrderStatus.PENDING;
        this.shippingAddress = shippingAddress;
        this.createdAt = LocalDateTime.now();
        this.totalBeforeDiscount = items.stream().map(OrderItem::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);

        if (discount != null) {
            UUID discountId = discount.getId();
            String discountName = discount.getName();
            Objects.requireNonNull(discountId, "Discount Id must not be null");
            Objects.requireNonNull(discountName, "Discount Name must not be null");
            Objects.requireNonNull(discountAmount, "Discount amount must not be null");
            if (discountName.isBlank()) throw new IllegalArgumentException("Discount Name must not be empty");
            if (discountAmount.compareTo(BigDecimal.ZERO) <= 0) throw new IllegalArgumentException("Discount amount must be greater than ZERO");
            if (discountAmount.compareTo(totalBeforeDiscount) > 0) throw new IllegalArgumentException("Discount amount must be less than TotalAmount before discount");

            this.totalAmount = totalBeforeDiscount.subtract(discountAmount);
            this.discountId = discountId;
            this.discountName = discountName;
            this.discountAmount = discountAmount;
        } else {
            this.totalAmount = totalBeforeDiscount;
            this.discountId = null;
            this.discountName = null;
            this.discountAmount = BigDecimal.ZERO;
        }
    }
    /* CONSTRUCTORS */

    /* GETTERS */
    public UUID getId() {
        return id;
    }

    public UUID getCustomerID() {
        return customerID;
    }

    public synchronized List<OrderItem> getItems() {
        return List.copyOf(items);
    }

    public synchronized OrderStatus getStatus() {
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

    public UUID getDiscountId() {
        return discountId;
    }

    public String getDiscountName() {
        return discountName;
    }

    public BigDecimal getDiscountAmount() {
        return discountAmount;
    }

    public BigDecimal getTotalBeforeDiscount() {
        return totalBeforeDiscount;
    }

    /* GETTERS */

    /* METHODS */
    public synchronized void advanceStatus() {
        switch (this.status) {
            case OrderStatus.CANCELLED -> throw new InvalidOrderStatusException("You can't change Cancelled Status");
            case OrderStatus.DELIVERED -> throw new InvalidOrderStatusException("You can't change Delivered Status");
            case OrderStatus.SHIPPED -> throw new InvalidOrderStatusException("You can't change Shipped Status");
            case OrderStatus.PENDING -> this.status = OrderStatus.CONFIRMED;
            case OrderStatus.CONFIRMED -> this.status = OrderStatus.PROCESSING;
            case OrderStatus.PROCESSING -> this.status = OrderStatus.SHIPPED;
        }
    }

    public synchronized void cancel() {
        if (this.status == OrderStatus.DELIVERED ||
                this.status == OrderStatus.CONFIRMED ||
                this.status == OrderStatus.SHIPPED ||
                this.status == OrderStatus.CANCELLED)
            throw new InvalidOrderStatusException("You can't cancel this Order");
        this.status = OrderStatus.CANCELLED;
    }

    public synchronized int getItemCount() {
        return items.size();
    }
    /* METHODS */

    /* SERIALIZATION */
    @Serial
    private synchronized void writeObject(ObjectOutputStream out) throws IOException {
        out.defaultWriteObject();
    }
    /* SERIALIZATION */
}
