package com.ecommerce.repository;

import com.ecommerce.model.Order;
import com.ecommerce.model.Product;
import com.ecommerce.model.enums.OrderStatus;

import java.time.LocalDateTime;
import java.util.*;

public class OrderRepositoryClass implements OrderRepository {
    private final Map<UUID, Order> orders = new HashMap<>();

    @Override
    public synchronized Map<UUID, Order> getDataSnapshot() {
        return Map.copyOf(orders);
    }

    @Override
    public synchronized void restoreData(Map<UUID, Order> data) {
        Objects.requireNonNull(data, "Order data must not be null");

        if (data.values().stream().anyMatch(Objects::isNull)
                || data.keySet().stream().anyMatch(Objects::isNull))
            throw new IllegalArgumentException("Some data are null in this MAP");

        data.forEach((uuid, order) -> {
            if (!uuid.equals(order.getId()))
                throw new IllegalArgumentException("Data is broken");
        });

        orders.clear();
        this.orders.putAll(data);
    }

    @Override
    public List<Order> findByCustomerId(UUID customerID) {
        Objects.requireNonNull(customerID, "CustomerId must not be null");
        Map<UUID, Order> orders = getDataSnapshot();
        return orders
                .values()
                .stream()
                .filter(order -> order.getCustomerID().equals(customerID))
                .toList();
    }

    @Override
    public List<Order> findByStatus(OrderStatus status) {
        Objects.requireNonNull(status, "Status must not be null");
        Map<UUID, Order> orders = getDataSnapshot();
        return orders.values().stream().filter(order -> order.getStatus().equals(status)).toList();
    }

    @Override
    public List<Order> findByDateRange(LocalDateTime firstDate, LocalDateTime lastDate) {
        Objects.requireNonNull(firstDate, "firstDate must not be null");
        Objects.requireNonNull(lastDate, "lastDate must not be null");

        if (firstDate.isAfter(lastDate))
            throw new IllegalArgumentException("firstDate is after lastDate");

        Map<UUID, Order> orders = getDataSnapshot();
        return orders
                .values()
                .stream()
                .filter(order -> !order.getCreatedAt().isBefore(firstDate)
                        && !order.getCreatedAt().isAfter(lastDate))
                .toList();
    }

    @Override
    public synchronized Order save(Order order) {
        Objects.requireNonNull(order, "Order must not be null");
        orders.put(order.getId(), order);
        return order;
    }

    @Override
    public synchronized Optional<Order> findById(UUID orderId) {
        Objects.requireNonNull(orderId, "OrderId must not be null");
        return Optional.ofNullable(orders.get(orderId));
    }

    @Override
    public List<Order> findAll() {
        Map<UUID, Order> orders = getDataSnapshot();
        return orders
                .values()
                .stream()
                .toList();
    }

    @Override
    public synchronized void deleteById(UUID orderId) {
        Objects.requireNonNull(orderId, "OrderId must not be null");
        orders.remove(orderId);
    }
}
