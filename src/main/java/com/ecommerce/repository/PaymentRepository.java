package com.ecommerce.repository;

import com.ecommerce.model.Payment;
import com.ecommerce.model.enums.PaymentStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PaymentRepository extends Repository<Payment, UUID> {
    List<Payment> findByOrderId(UUID orderId);
    Optional<Payment> findByTransactionId(UUID transactionId);
    List<Payment> findByStatus(PaymentStatus status);
}
