package com.dualedge.career.dto.response;

import com.dualedge.career.entity.OrderItem;
import com.dualedge.career.entity.enums.OrderItemType;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderItemResponse(
        UUID id,
        UUID orderId,
        OrderItemType itemType,
        UUID productId,
        UUID referenceId,
        String itemName,
        Integer quantity,
        BigDecimal unitPrice,
        BigDecimal totalPrice
) {

    public static OrderItemResponse from(OrderItem item) {
        return new OrderItemResponse(
                item.getId(),
                item.getOrder() != null ? item.getOrder().getId() : null,
                item.getItemType(),
                item.getProduct() != null ? item.getProduct().getId() : null,
                item.getReferenceId(),
                item.getItemName(),
                item.getQuantity(),
                item.getUnitPrice(),
                item.getTotalPrice()
        );
    }
}
