package com.ecommerce.repository;

import com.ecommerce.model.Order;
import com.ecommerce.model.Product;
import com.ecommerce.model.enums.OrderStatus;

import java.time.LocalDateTime;
import java.util.*;

public class OrderRepositoryClass implements OrderRepository {
    private final Map<UUID, Order> orders = new HashMap<>();

    @Override
    public Map<UUID, Order> getDataSnapshot() {
        return Map.copyOf(orders);
    }

    @Override
    public void restoreData(Map<UUID, Order> data) {
        Objects.requireNonNull(data, "Order data must not be null");
        orders.clear();
        this.orders.putAll(data);
    }

    @Override
    public List<Order> findByCustomerId(UUID customerID) {
        Objects.requireNonNull(customerID, "CustomerId must not be null");
        return orders.values().stream().filter(order -> order.getCustomerID().equals(customerID)).toList();
    }

    @Override
    public List<Order> findByStatus(OrderStatus status) {
        Objects.requireNonNull(status, "Status must not be null");
        return orders.values().stream().filter(order -> order.getStatus().equals(status)).toList();
    }

    @Override
    public List<Order> findByDateRange(LocalDateTime firstDate, LocalDateTime lastDate) {
        Objects.requireNonNull(firstDate, "firstDate must not be null");
        Objects.requireNonNull(lastDate, "lastDate must not be null");

        if (!firstDate.isBefore(lastDate))
            throw new IllegalArgumentException("firstDate is after lastDate");

        return orders
                .values()
                .stream()
                .filter(order -> !order.getCreatedAt().isBefore(firstDate)
                        && !order.getCreatedAt().isAfter(lastDate))
                .toList();
    }

    @Override
    public Order save(Order order) {
        Objects.requireNonNull(order, "Order must not be null");
        orders.put(order.getId(), order);
        return order;
    }

    @Override
    public Optional<Order> findById(UUID orderId) {
        Objects.requireNonNull(orderId, "OrderId must not be null");
        return Optional.ofNullable(orders.get(orderId));
    }

    @Override
    public List<Order> findAll() {
        return orders
                .values()
                .stream()
                .toList();
    }

    @Override
    public void deleteById(UUID orderId) {
        Objects.requireNonNull(orderId, "OrderId must not be null");
        orders.remove(orderId);
    }
}
