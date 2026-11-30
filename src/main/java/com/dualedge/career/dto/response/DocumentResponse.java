package com.dualedge.career.dto.response;

import com.dualedge.career.entity.Document;
import com.dualedge.career.entity.enums.DocumentType;
import com.dualedge.career.entity.enums.VerificationStatus;

import java.time.Instant;
import java.util.UUID;

public record DocumentResponse(
        UUID id,
        UUID studentId,
        DocumentType documentType,
        String fileName,
        String storageKey,
        Long fileSizeBytes,
        String mimeType,
        VerificationStatus verificationStatus,
        UUID verifiedByUserId,
        String rejectionReason,
        Instant uploadedAt,
        Instant verifiedAt
) {

    public static DocumentResponse from(Document document) {
        return new DocumentResponse(
                document.getId(),
                document.getStudent() != null ? document.getStudent().getId() : null,
                document.getDocumentType(),
                document.getFileName(),
                document.getStorageKey(),
                document.getFileSizeBytes(),
                document.getMimeType(),
                document.getVerificationStatus(),
                document.getVerifiedBy() != null ? document.getVerifiedBy().getId() : null,
                document.getRejectionReason(),
                document.getUploadedAt(),
                document.getVerifiedAt()
        );
    }
}
