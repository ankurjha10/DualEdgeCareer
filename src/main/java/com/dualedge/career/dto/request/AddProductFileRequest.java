package com.dualedge.career.dto.request;

import jakarta.validation.constraints.NotBlank;

public record AddProductFileRequest(
        @NotBlank String fileName,
        @NotBlank String storageKey,
        Long fileSizeBytes,
        String mimeType,
        Integer displayOrder,
        Boolean isPreview
) {
}
