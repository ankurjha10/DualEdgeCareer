package com.dualedge.career.dto.response;

import com.dualedge.career.entity.Order;
import com.dualedge.career.entity.enums.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record OrderResponse(
        UUID id,
        String orderNumber,
        UUID userId,
        BigDecimal subtotalAmount,
        BigDecimal discountAmount,
        BigDecimal gstAmount,
        BigDecimal totalAmount,
        OrderStatus orderStatus,
        Instant createdAt,
        Instant updatedAt
) {

    public static OrderResponse from(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getOrderNumber(),
                order.getUser() != null ? order.getUser().getId() : null,
                order.getSubtotalAmount(),
                order.getDiscountAmount(),
                order.getGstAmount(),
                order.getTotalAmount(),
                order.getOrderStatus(),
                order.getCreatedAt(),
                order.getUpdatedAt()
        );
    }
}
