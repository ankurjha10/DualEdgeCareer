package com.dualedge.career.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record RazorpayCreateOrderRequest(
        @NotNull(message = "Amount is required")
        @Min(value = 100, message = "Minimum amount is 100 paise")
        Long amount,
        String currency,
        String receipt,
        UUID orderId
) {
}
