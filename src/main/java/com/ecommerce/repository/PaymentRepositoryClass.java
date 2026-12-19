package com.ecommerce.repository;

import com.ecommerce.model.Payment;
import com.ecommerce.model.Product;
import com.ecommerce.model.enums.PaymentStatus;

import java.util.*;

public class PaymentRepositoryClass implements PaymentRepository {
    private final Map<UUID, Payment> payments = new HashMap<>();

    @Override
    public synchronized Map<UUID, Payment> getDataSnapshot() {
        return Map.copyOf(payments);
    }

    @Override
    public synchronized void restoreData(Map<UUID, Payment> data) {
        Objects.requireNonNull(data, "Payment data must not be null");

        if (data.values().stream().anyMatch(Objects::isNull)
                || data.keySet().stream().anyMatch(Objects::isNull))
            throw new IllegalArgumentException("Some data are null in this MAP");

        data.forEach((uuid, payment) -> {
            if (!uuid.equals(payment.getId()))
                throw new IllegalArgumentException("Data is broken");
        });


        payments.clear();
        this.payments.putAll(data);
    }

    @Override
    public List<Payment> findByOrderId(UUID orderId) {
        Objects.requireNonNull(orderId, "Order id must not be null");
        Map<UUID, Payment> payments = getDataSnapshot();
        return payments
                .values()
                .stream()
                .filter(payment -> payment.getOrderId().equals(orderId))
                .toList();
    }

    @Override
    public Optional<Payment> findByTransactionId(UUID transactionId) {
        Objects.requireNonNull(transactionId, "Transaction Id must not be null");
        Map<UUID, Payment> payments = getDataSnapshot();
        return payments
                .values()
                .stream()
                .filter(payment -> payment.getTransactionId().equals(transactionId))
                .findFirst();
    }

    @Override
    public List<Payment> findByStatus(PaymentStatus status) {
        Objects.requireNonNull(status, "Payment status must not be null");
        Map<UUID, Payment> payments = getDataSnapshot();
        return payments.values().stream().filter(payment -> payment.getStatus().equals(status)).toList();
    }

    @Override
    public synchronized Payment save(Payment payment) {
        Objects.requireNonNull(payment, "Payment must not be null");
        payments.put(payment.getId(), payment);
        return payment;
    }

    @Override
    public synchronized Optional<Payment> findById(UUID paymentId) {
        Objects.requireNonNull(paymentId, "Payment Id must not be null");
        return Optional.ofNullable(payments.get(paymentId));
    }

    @Override
    public List<Payment> findAll() {
        Map<UUID, Payment> payments = getDataSnapshot();
        return payments
                .values()
                .stream()
                .toList();
    }

    @Override
    public synchronized void deleteById(UUID paymentId) {
        Objects.requireNonNull(paymentId, "Payment Id must not be null");
        payments.remove(paymentId);
    }
}
