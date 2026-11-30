package com.dualedge.career.dto.request;

import com.dualedge.career.entity.enums.DocumentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record UploadDocumentRequest(
        @NotNull UUID studentId,
        @NotNull DocumentType documentType,
        @NotBlank String fileName,
        @NotBlank String storageKey,
        Long fileSizeBytes,
        String mimeType
) {
}
