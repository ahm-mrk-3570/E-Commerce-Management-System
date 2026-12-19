package com.ecommerce.service;

import com.ecommerce.concurrent.CommerceLock;
import com.ecommerce.exception.order.OrderNotFoundException;
import com.ecommerce.exception.payment.InvalidPaymentException;
import com.ecommerce.exception.payment.PaymentNotFoundException;
import com.ecommerce.model.Order;
import com.ecommerce.model.Payment;
import com.ecommerce.model.enums.OrderStatus;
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
    private final PaymentProcessor paymentProcessor;
    private final CommerceLock lock = CommerceLock.getInstance();

    public PaymentService(OrderRepository orderRepository, PaymentRepository paymentRepository, PaymentProcessor paymentProcessor) {
        Objects.requireNonNull(orderRepository, "OrderRepository must not be null");
        Objects.requireNonNull(paymentRepository, "PaymentRepository must not be null");
        Objects.requireNonNull(paymentProcessor, "PaymentProcessor must not be null");
        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
        this.paymentProcessor = paymentProcessor;
    }

    public Payment processPayment(UUID orderId, BigDecimal amount, PaymentMethod method) {
        synchronized (lock) {
            Objects.requireNonNull(orderId, "Order Id must not be null");
            Objects.requireNonNull(amount, "Amount must not be null");
            Objects.requireNonNull(method, "Payment Method must not be null");

            if (amount.compareTo(BigDecimal.ZERO) <= 0)
                throw new IllegalArgumentException("Amount must be greater than ZERO");

            Order order = orderRepository.findById(orderId)
                    .orElseThrow(() -> new OrderNotFoundException("Order not found"));

            if (order.getTotalAmount().compareTo(amount) != 0)
                throw new InvalidPaymentException("Total Amount doesn't equal to input amount");

            if (order.getStatus().equals(OrderStatus.CANCELLED)
                    || order.getStatus().equals(OrderStatus.DELIVERED)
                    || order.getStatus().equals(OrderStatus.SHIPPED))
                throw new InvalidPaymentException("This order can not be continued");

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
                else if (hasAnyFailedPayment)
                    return executePayment(amount, method, order);
                else throw new IllegalStateException("Something went wrong");
            } else
                return executePayment(amount, method, order);
        }
    }

    private Payment executePayment(BigDecimal amount, PaymentMethod method, Order order) {
        PaymentResult paymentResult = paymentProcessor.process(order.getId(), amount, method);
        Payment payment = paymentRepository.save(new Payment(order, amount, method, paymentResult.getTransactionId()));

        if (paymentResult.isSuccess()) {
            payment.updateStatus(PaymentStatus.SUCCESS);
        } else {
            payment.updateStatus(PaymentStatus.FAILED);
        }
        return payment;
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
        synchronized (lock) {
            Objects.requireNonNull(paymentId, "Payment Id must not be null");
            Payment payment = paymentRepository.findById(paymentId)
                    .orElseThrow(() -> new PaymentNotFoundException("Payment not found"));

            if (payment.getStatus().equals(PaymentStatus.SUCCESS))
                payment.updateStatus(PaymentStatus.REFUNDED);
            else throw new InvalidPaymentException("Payment can't be continued");
        }
    }

    public Payment retryPayment(UUID paymentId, PaymentMethod method) {
        synchronized (lock) {
            Objects.requireNonNull(paymentId, "Payment Id must not be null");
            Objects.requireNonNull(method, "Payment Method must not be null");
            Payment payment = paymentRepository.findById(paymentId)
                    .orElseThrow(() -> new PaymentNotFoundException("Payment not found"));

            if (!payment.getStatus().equals(PaymentStatus.FAILED))
                throw new InvalidPaymentException("this order hasn't permission to retry");

            Order order = orderRepository.findById(payment.getOrderId())
                    .orElseThrow(() -> new OrderNotFoundException("Order not found"));

            if (order.getStatus().equals(OrderStatus.CANCELLED)
                    || order.getStatus().equals(OrderStatus.DELIVERED)
                    || order.getStatus().equals(OrderStatus.SHIPPED))
                throw new InvalidPaymentException("This order can not be continued");

            List<Payment> payments = paymentRepository.findByOrderId(order.getId());

            payments.forEach(payment1 -> {
                if (!payment1.getId().equals(paymentId)) {
                    if (payment1.getStatus() == PaymentStatus.SUCCESS
                            || payment1.getStatus() == PaymentStatus.PENDING)
                        throw new InvalidPaymentException("Retry isn't possible");
                }
            });

            return executePayment(payment.getAmount(), method, order);
        }
    }

}