package com.ecommerce.report.service;

import com.ecommerce.model.Order;
import com.ecommerce.model.enums.OrderStatus;
import com.ecommerce.report.model.SalesReportData;
import com.ecommerce.repository.OrderRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public class SalesReportService {
    private final OrderRepository orderRepository;

    public SalesReportService(OrderRepository orderRepository) {
        Objects.requireNonNull(orderRepository, "OrderRepository must not be null");
        this.orderRepository = orderRepository;
    }

    public SalesReportData generateSalesReport() {
        List<Order> validOrders = orderRepository.findAll().stream()
                .filter(order -> order.getStatus() != OrderStatus.CANCELLED
                        && order.getStatus() != OrderStatus.PENDING)
                .toList();
        return getSalesReportData(validOrders);
    }

    public SalesReportData generateSalesReport(LocalDateTime start, LocalDateTime end) {
        Objects.requireNonNull(start, "Start date must not be null");
        Objects.requireNonNull(end, "End date must not be null");

        if (start.isAfter(end))
            throw new IllegalArgumentException("Start date must not be after end date");

        List<Order> validOrders = orderRepository.findAll().stream()
                .filter(order -> order.getStatus() != OrderStatus.CANCELLED
                        && order.getStatus() != OrderStatus.PENDING
                        && !(order.getCreatedAt().isBefore(start))
                        && !(order.getCreatedAt().isAfter(end)))
                .toList();
        return getSalesReportData(validOrders);
    }

    private static SalesReportData getSalesReportData(List<Order> validOrders) {
        long totalOrders = validOrders.size();

        BigDecimal totalRevenue = validOrders.stream()
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal averageOrderAmount;

        if (totalOrders == 0)
            averageOrderAmount = BigDecimal.ZERO;
        else
            averageOrderAmount = totalRevenue.divide(BigDecimal.valueOf(totalOrders), 2, RoundingMode.HALF_UP);

        return new SalesReportData(totalOrders, totalRevenue, averageOrderAmount);
    }

    public Map<OrderStatus, Long> getOrdersByStatus() {
        Map<OrderStatus, Long> ordersByStatus = new EnumMap<>(OrderStatus.class);

        for (OrderStatus status : OrderStatus.values()) {
            ordersByStatus.put(status, 0L);
        }

        Map<OrderStatus, Long> groupedOrders = orderRepository.findAll().stream()
                .collect(Collectors.groupingBy(Order::getStatus, Collectors.counting()));

        ordersByStatus.putAll(groupedOrders);

        return ordersByStatus;
    }
}
