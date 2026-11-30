package com.dualedge.career.dto.request;

import com.dualedge.career.entity.enums.OrderItemType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateOrderItemRequest(
        @NotNull OrderItemType itemType,
        UUID productId,
        UUID referenceId,
        @NotNull @Min(1) Integer quantity
) {
}
