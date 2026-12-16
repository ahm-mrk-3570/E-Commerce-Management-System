package com.ecommerce.report.service;

import com.ecommerce.model.Customer;
import com.ecommerce.model.Order;
import com.ecommerce.model.OrderItem;
import com.ecommerce.model.User;
import com.ecommerce.model.enums.OrderStatus;
import com.ecommerce.model.enums.UserRole;
import com.ecommerce.report.model.CustomerReportData;
import com.ecommerce.repository.OrderRepository;
import com.ecommerce.repository.UserRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class CustomerReportService {
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    public CustomerReportService(UserRepository userRepository, OrderRepository orderRepository) {
        Objects.requireNonNull(userRepository, "UserRepository must not be null");
        Objects.requireNonNull(orderRepository, "OrderRepository must not be null");
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
    }

    public CustomerReportData generateCustomerReport() {
        List<User> allUsers = userRepository.findAll();
        List<Customer> allCustomers = new ArrayList<>();
        List<Customer> customersWithOrders = new ArrayList<>();
        List<Customer> customersWithoutOrders = new ArrayList<>();
        List<Order> validOrders = orderRepository.findAll().stream()
                .filter(order -> order.getStatus() != OrderStatus.CANCELLED
                        && order.getStatus() != OrderStatus.PENDING)
                .toList();

        allUsers.forEach(user -> {
            if (user.getRole().equals(UserRole.CUSTOMER))
                if (user instanceof Customer customer)
                    allCustomers.add(customer);
        });

        allCustomers.forEach(customer -> {
            if (validOrders.stream().anyMatch(order -> order.getCustomerID().equals(customer.getId())))
                customersWithOrders.add(customer);
            else customersWithoutOrders.add(customer);
        });

        long totalCustomers = allCustomers.size();
        long totalCustomersWithOrder = customersWithOrders.size();
        long totalCustomersWithoutOrder = customersWithoutOrders.size();
        long totalValidOrders = validOrders.size();

        BigDecimal totalRevenue = validOrders.stream()
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal averageOrderAmount;

        if (totalValidOrders == 0)
            averageOrderAmount = BigDecimal.ZERO;
        else
            averageOrderAmount = totalRevenue.divide(BigDecimal.valueOf(totalValidOrders), 2, RoundingMode.HALF_UP);

        return new CustomerReportData(totalCustomers
                ,totalCustomersWithOrder
                ,totalCustomersWithoutOrder
                ,totalValidOrders
                ,totalRevenue
                ,averageOrderAmount);
    }
}
