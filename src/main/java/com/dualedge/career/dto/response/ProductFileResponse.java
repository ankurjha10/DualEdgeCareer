package com.dualedge.career.dto.response;

import com.dualedge.career.entity.ProductFile;

import java.time.Instant;
import java.util.UUID;

public record ProductFileResponse(
        UUID id,
        UUID productId,
        String fileName,
        String storageKey,
        Long fileSizeBytes,
        String mimeType,
        Integer displayOrder,
        Boolean isPreview,
        Instant createdAt
) {

    public static ProductFileResponse from(ProductFile file) {
        return new ProductFileResponse(
                file.getId(),
                file.getProduct() != null ? file.getProduct().getId() : null,
                file.getFileName(),
                file.getStorageKey(),
                file.getFileSizeBytes(),
                file.getMimeType(),
                file.getDisplayOrder(),
                file.getIsPreview(),
                file.getCreatedAt()
        );
    }
}
