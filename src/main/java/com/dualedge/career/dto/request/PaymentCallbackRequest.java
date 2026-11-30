package com.dualedge.career.dto.request;

import com.dualedge.career.entity.enums.PaymentStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Map;

public record PaymentCallbackRequest(
        @NotBlank String gatewayOrderId,
        String transactionId,
        String paymentMethod,
        @NotNull PaymentStatus paymentStatus,
        Map<String, Object> gatewayResponse
) {
}
