package com.dualedge.career.repository;

import com.dualedge.career.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PaymentRepository extends JpaRepository<Payment, UUID> {

    Optional<Payment> findByGatewayOrderId(String gatewayOrderId);

    Optional<Payment> findByTransactionId(String transactionId);

    List<Payment> findByOrderIdOrderByCreatedAtDesc(UUID orderId);
}
