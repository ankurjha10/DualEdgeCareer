package com.dualedge.career.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record CreateOrderRequest(
        @NotNull UUID userId,
        BigDecimal discountAmount,
        @NotEmpty @Valid List<CreateOrderItemRequest> items
) {
}
