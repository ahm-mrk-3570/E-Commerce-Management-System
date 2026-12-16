package com.ecommerce.report.model;

import java.math.BigDecimal;
import java.util.Objects;

public record ProductReportData(long totalProducts, long soldProducts, long unsoldProducts,
                                long totalUnitsSold, BigDecimal totalRevenue) {
    public ProductReportData {
        Objects.requireNonNull(totalRevenue, "TotalRevenue must not be null");
        if (totalProducts < 0 || soldProducts < 0 || unsoldProducts < 0 || totalUnitsSold < 0)
            throw new IllegalArgumentException("Value must be greater than ZERO");

        if (soldProducts + unsoldProducts != totalProducts)
            throw new IllegalArgumentException("Total products must equal the sum of sold and unsold products");
    }
}
