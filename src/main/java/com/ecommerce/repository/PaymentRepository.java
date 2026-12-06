package com.ecommerce.repository;

import com.ecommerce.model.Payment;

import java.util.Optional;
import java.util.UUID;

public interface PaymentRepository extends Repository<Payment, UUID> {
    Optional<Payment> findByOrderId(UUID orderID);
    Optional<Payment> findByTransactionId(UUID transactionId);
}
