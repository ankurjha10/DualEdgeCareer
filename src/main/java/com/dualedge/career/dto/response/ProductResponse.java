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
        UUID subjectId,
        UUID mockTestId,
        BigDecimal price,
        BigDecimal discountedPrice,
        BigDecimal gstPercentage,
        Boolean isActive,
        Instant createdAt,
        Instant updatedAt
) {

    public static ProductResponse from(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getProductType(),
                product.getExam() != null ? product.getExam().getId() : null,
                product.getSubject() != null ? product.getSubject().getId() : null,
                product.getMockTest() != null ? product.getMockTest().getId() : null,
                product.getPrice(),
                product.getDiscountedPrice(),
                product.getGstPercentage(),
                product.getIsActive(),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }
}
