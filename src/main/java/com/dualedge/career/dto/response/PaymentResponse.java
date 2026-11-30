package com.dualedge.career.dto.response;

import com.dualedge.career.entity.Payment;
import com.dualedge.career.entity.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record PaymentResponse(
        UUID id,
        UUID orderId,
        String paymentGateway,
        String gatewayOrderId,
        String transactionId,
        BigDecimal amount,
        String currency,
        String paymentMethod,
        PaymentStatus paymentStatus,
        Map<String, Object> gatewayResponse,
        Instant paidAt,
        Instant createdAt
) {

    public static PaymentResponse from(Payment payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getOrder() != null ? payment.getOrder().getId() : null,
                payment.getPaymentGateway(),
                payment.getGatewayOrderId(),
                payment.getTransactionId(),
                payment.getAmount(),
                payment.getCurrency(),
                payment.getPaymentMethod(),
                payment.getPaymentStatus(),
                payment.getGatewayResponse(),
                payment.getPaidAt(),
                payment.getCreatedAt()
        );
    }
}
