package com.dualedge.career.dto.request;

import jakarta.validation.constraints.NotBlank;

public record InitiatePaymentRequest(
        @NotBlank String paymentGateway,
        String gatewayOrderId
) {
}
