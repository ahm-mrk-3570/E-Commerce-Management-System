package com.ecommerce.model;

import com.ecommerce.model.enums.OrderStatus;
import com.ecommerce.model.enums.ProductStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class Order {
    private UUID id;
    private UUID customerID;
    private List<OrderItem> items;
    private OrderStatus status;
    private BigDecimal totalAmount;
    private Address shippingAddress;
    private LocalDateTime createdAt;

    public Order(Customer customer, List<OrderItem> items, OrderStatus status, Address shippingAddress) {
        this.id = UUID.randomUUID();
        this.customerID = customer.getId();
        this.items = items;
        this.status = status;
        this.totalAmount = items.stream().map(OrderItem::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);;
        this.shippingAddress = shippingAddress;
        this.createdAt = LocalDateTime.now();
    }

    public void updateStatus(OrderStatus status) {
        this.status = status;
    }

    public void cancel() {
        this.status = OrderStatus.CANCELLED;
    }

    public int getItemCount() {
        return items.size();
    }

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
}
