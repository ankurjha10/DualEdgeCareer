package com.dualedge.career.dto.request;

import com.dualedge.career.entity.enums.ProductType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateProductRequest(
        @NotBlank String name,
        String description,
        @NotNull ProductType productType,
        UUID examId,
        @NotNull BigDecimal price,
        BigDecimal discountedPrice,
        BigDecimal gstPercentage,
        String pdfStorageKey,
        String thumbnailStorageKey,
        Long fileSizeBytes
) {
}
