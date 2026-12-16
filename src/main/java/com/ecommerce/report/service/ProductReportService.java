package com.ecommerce.report.service;

import com.ecommerce.exception.product.ProductNotFoundException;
import com.ecommerce.model.Order;
import com.ecommerce.model.OrderItem;
import com.ecommerce.model.Product;
import com.ecommerce.model.enums.OrderStatus;
import com.ecommerce.model.enums.ProductStatus;
import com.ecommerce.report.model.ProductReportData;
import com.ecommerce.repository.OrderRepository;
import com.ecommerce.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Stream;

public class ProductReportService {
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    public ProductReportService(ProductRepository productRepository, OrderRepository orderRepository) {
        Objects.requireNonNull(productRepository, "ProductRepository must not be null");
        Objects.requireNonNull(orderRepository, "OrderRepository must not be null");
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
    }

    public ProductReportData generateProductReport() {
        List<Product> allProducts = productRepository.findAll();

        long totalProducts = allProducts.size();

        Set<Product> soldedProducts = new HashSet<>();
        Set<Product> unsoldedProducts = new HashSet<>();

        List<Order> validOrders = orderRepository.findAll().stream()
                .filter(order -> order.getStatus() != OrderStatus.CANCELLED
                        && order.getStatus() != OrderStatus.PENDING)
                .toList();

        List<OrderItem> orderItems = validOrders.stream()
                .flatMap(order -> order.getItems().stream())
                .toList();

        orderItems.forEach(orderItem -> {
            allProducts.forEach(product -> {
                if (product.getId().equals(orderItem.getProductId())) soldedProducts.add(product);
            });
        });

        allProducts.forEach(product -> {
            if (soldedProducts.stream().noneMatch(soldedProduct -> product.getId().equals(soldedProduct.getId())))
                unsoldedProducts.add(product);
        });

        long totalSoldedProducts = soldedProducts.size();
        long totalUnsoldedProducts = unsoldedProducts.size();

        long totalUnitSold = orderItems
                .stream()
                .mapToLong(OrderItem::getQuantity)
                .sum();

        BigDecimal totalRevenue = orderItems.stream()
                .map(OrderItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new ProductReportData(totalProducts, totalSoldedProducts, totalUnsoldedProducts, totalUnitSold, totalRevenue);
    }
}
