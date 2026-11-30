package com.dualedge.career.dto.response;

import com.dualedge.career.entity.Product;
import com.dualedge.career.entity.enums.ProductType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ProductResponse(
        UUID id,
        String name,
        String description,
        ProductType productType,
        UUID examId,
        BigDecimal price,
        BigDecimal discountedPrice,
        BigDecimal gstPercentage,
        String pdfStorageKey,
        String thumbnailStorageKey,
        Long fileSizeBytes,
        Boolean isPublished,
        Boolean isActive,
        Instant createdAt,
        Instant updatedAt
) {

    public static ProductResponse from(Product p) {
        return new ProductResponse(
                p.getId(),
                p.getName(),
                p.getDescription(),
                p.getProductType(),
                p.getExam() != null ? p.getExam().getId() : null,
                p.getPrice(),
                p.getDiscountedPrice(),
                p.getGstPercentage(),
                p.getPdfStorageKey(),
                p.getThumbnailStorageKey(),
                p.getFileSizeBytes(),
                p.getIsPublished(),
                p.getIsActive(),
                p.getCreatedAt(),
                p.getUpdatedAt()
        );
    }
}
