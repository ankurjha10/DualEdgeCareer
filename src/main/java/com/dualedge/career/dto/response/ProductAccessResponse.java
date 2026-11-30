package com.dualedge.career.dto.response;

import com.dualedge.career.entity.ProductAccess;

import java.time.Instant;
import java.util.UUID;

public record ProductAccessResponse(
        UUID id,
        UUID userId,
        UUID productId,
        UUID orderItemId,
        Boolean isActive,
        Instant accessGrantedAt,
        Instant accessExpiresAt
) {

    public static ProductAccessResponse from(ProductAccess access) {
        return new ProductAccessResponse(
                access.getId(),
                access.getUser() != null ? access.getUser().getId() : null,
                access.getProduct() != null ? access.getProduct().getId() : null,
                access.getOrderItem() != null ? access.getOrderItem().getId() : null,
                access.getIsActive(),
                access.getAccessGrantedAt(),
                access.getAccessExpiresAt()
        );
    }
}
