package com.ecommerce.report.model;

import java.math.BigDecimal;
import java.util.Objects;

public record CustomerReportData(long totalCustomers, long customersWithOrders,
                                 long customersWithoutOrders, long totalOrders,
                                 BigDecimal totalRevenue, BigDecimal averageOrderAmount) {
    public CustomerReportData {
        Objects.requireNonNull(totalRevenue, "TotalRevenue must not be null");
        Objects.requireNonNull(averageOrderAmount, "AverageOrderAmount must not be null");

        if (totalCustomers < 0 || customersWithOrders < 0 || customersWithoutOrders < 0 || totalOrders < 0)
            throw new IllegalArgumentException("Value must be greater than ZERO");

        if (totalRevenue.compareTo(BigDecimal.ZERO) < 0)
            throw new IllegalArgumentException("TotalRevenue must be greater or Equal to ZERO");

        if (averageOrderAmount.compareTo(BigDecimal.ZERO) < 0)
            throw new IllegalArgumentException("AverageOrderAmount must be greater or Equal to ZERO");
    }
}
