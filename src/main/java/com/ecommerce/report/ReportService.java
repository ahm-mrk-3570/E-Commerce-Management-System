package com.ecommerce.report;

import com.ecommerce.report.model.CustomerReportData;
import com.ecommerce.report.model.ProductReportData;
import com.ecommerce.report.model.SalesReportData;
import com.ecommerce.report.service.CustomerReportService;
import com.ecommerce.report.service.ProductReportService;
import com.ecommerce.report.service.SalesReportService;

import java.time.LocalDateTime;
import java.util.Objects;

public class ReportService {
    private final SalesReportService salesReportService;
    private final ProductReportService productReportService;
    private final CustomerReportService customerReportService;

    public ReportService(SalesReportService salesReportService, ProductReportService productReportService, CustomerReportService customerReportService) {
        Objects.requireNonNull(salesReportService, "SalesReportService must not be null");
        Objects.requireNonNull(productReportService, "ProductReportService must not be null");
        Objects.requireNonNull(customerReportService, "CustomerReportService must not be null");
        this.salesReportService = salesReportService;
        this.productReportService = productReportService;
        this.customerReportService = customerReportService;
    }

    public SalesReportData generateSalesReport() {
        return salesReportService.generateSalesReport();
    }

    public SalesReportData generateSalesReport(LocalDateTime start, LocalDateTime end) {
        return salesReportService.generateSalesReport(start, end);
    }

    public ProductReportData generateProductReport() {
        return productReportService.generateProductReport();
    }

    public CustomerReportData generateCustomerReport() {
        return customerReportService.generateCustomerReport();
    }
}
