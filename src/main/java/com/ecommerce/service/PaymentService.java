package com.ecommerce.service;

import com.ecommerce.exception.base.BusinessException;
import com.ecommerce.exception.order.OrderNotFoundException;
import com.ecommerce.exception.payment.InvalidPaymentException;
import com.ecommerce.exception.payment.PaymentNotFoundException;
import com.ecommerce.model.Order;
import com.ecommerce.model.Payment;
import com.ecommerce.model.enums.PaymentMethod;
import com.ecommerce.model.enums.PaymentStatus;
import com.ecommerce.payment.PaymentProcessor;
import com.ecommerce.payment.PaymentResult;
import com.ecommerce.repository.OrderRepository;
import com.ecommerce.repository.PaymentRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public class PaymentService {
    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentProcessor paymentProcessor1;

    public PaymentService(OrderRepository orderRepository, PaymentRepository paymentRepository, PaymentProcessor paymentProcessor1) {
        Objects.requireNonNull(orderRepository, "OrderRepository must not be null");
        Objects.requireNonNull(paymentRepository, "PaymentRepository must not be null");
        Objects.requireNonNull(paymentProcessor1, "PaymentProcessor must not be null");
        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
        this.paymentProcessor1 = paymentProcessor1;
    }

    public Payment processPayment(UUID orderId, BigDecimal amount, PaymentMethod method) {
        Objects.requireNonNull(orderId, "Order Id must not be null");
        Objects.requireNonNull(amount, "Amount must not be null");
        Objects.requireNonNull(method, "Payment Method must not be null");

        if (amount.compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("Amount must be greater than ZERO");

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found"));

        if (order.getTotalAmount().compareTo(amount) != 0)
            throw new InvalidPaymentException("Total Amount doesn't equal to input amount");

        List<Payment> paymentByOrderId = paymentRepository.findByOrderId(orderId);
        if (!paymentByOrderId.isEmpty()) {
            boolean hasAnyCompletedPayment = paymentByOrderId
                    .stream()
                    .anyMatch(payment -> payment.getStatus().equals(PaymentStatus.SUCCESS));
            boolean hasAnyFailedPayment = paymentByOrderId
                    .stream()
                    .anyMatch(payment -> payment.getStatus().equals(PaymentStatus.FAILED));
            boolean hasAnyPendingPayment = paymentByOrderId
                    .stream()
                    .anyMatch(payment -> payment.getStatus().equals(PaymentStatus.PENDING));
            boolean hasAnyRefundedPayment = paymentByOrderId
                    .stream()
                    .anyMatch(payment -> payment.getStatus().equals(PaymentStatus.REFUNDED));

            if (hasAnyCompletedPayment)
                throw new InvalidPaymentException("This order has completed Payment.");

            if (hasAnyRefundedPayment)
                throw new InvalidPaymentException("This order has Refunded Payment.");

            if (hasAnyPendingPayment)
                throw new InvalidPaymentException("There is already a pending payment for this order.");
            else if (hasAnyFailedPayment) {
                PaymentResult paymentResult = paymentProcessor1.process(orderId, amount, method);
                Payment payment = paymentRepository.save(new Payment(order, amount, method, paymentResult.getTransactionId()));

                if (paymentResult.isSuccess()) {
                    payment.updateStatus(PaymentStatus.SUCCESS);
                } else {
                    payment.updateStatus(PaymentStatus.FAILED);
                }

                return payment;
            } else throw new IllegalStateException("Something went wrong");
        } else {
            PaymentResult paymentResult = paymentProcessor1.process(orderId, amount, method);
            Payment payment = paymentRepository.save(new Payment(order, amount, method, paymentResult.getTransactionId()));

            if (paymentResult.isSuccess()) {
                payment.updateStatus(PaymentStatus.SUCCESS);
            } else {
                payment.updateStatus(PaymentStatus.FAILED);
            }

            return payment;
        }
    }

    public Optional<Payment> getPaymentById(UUID paymentId) {
        Objects.requireNonNull(paymentId, "Payment Id must not be null");
        return paymentRepository.findById(paymentId);
    }

    public List<Payment> getPaymentsByOrderId(UUID orderId) {
        Objects.requireNonNull(orderId, "Order Id must not be null");
        return paymentRepository.findByOrderId(orderId);
    }

    public Optional<Payment> getPaymentByTransactionId(UUID transactionId) {
        Objects.requireNonNull(transactionId, "Transaction Id must not be null");
        return paymentRepository.findByTransactionId(transactionId);
    }

    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    public List<Payment> getPaymentsByStatus(PaymentStatus status) {
        Objects.requireNonNull(status, "Payment Status must not be null");
        return paymentRepository.findByStatus(status);
    }

    public void refundPayment(UUID paymentId) {
        Objects.requireNonNull(paymentId, "Payment Id must not be null");
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new PaymentNotFoundException("Payment not found"));

        payment.updateStatus(PaymentStatus.REFUNDED);
    }

    public Payment retryPayment(UUID paymentId, PaymentMethod method) {
        Objects.requireNonNull(paymentId, "Payment Id must not be null");
        Objects.requireNonNull(method, "Payment Method must not be null");
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new PaymentNotFoundException("Payment not found"));

        Order order = orderRepository.findById(payment.getOrderId())
                .orElseThrow(() -> new OrderNotFoundException("Order not found"));

        if (!payment.getStatus().equals(PaymentStatus.FAILED))
            throw new InvalidPaymentException("this order hasn't permission to retry");

        List<Payment> payments = paymentRepository.findByOrderId(order.getId());

        payments.forEach(payment1 -> {
            if (!payment1.getId().equals(paymentId)) {
                if (payment1.getStatus() == PaymentStatus.SUCCESS
                        || payment1.getStatus() == PaymentStatus.PENDING)
                    throw new InvalidPaymentException("Retry isn't possible");
            }
        });

        PaymentResult paymentResult = paymentProcessor1.process(order.getId(), payment.getAmount(), method);
        Payment payment1 = paymentRepository.save(new Payment(order, payment.getAmount(), method, paymentResult.getTransactionId()));

        if (paymentResult.isSuccess()) {
            payment1.updateStatus(PaymentStatus.SUCCESS);
        } else {
            payment1.updateStatus(PaymentStatus.FAILED);
        }

        return payment1;
    }
}
