package com.dualedge.career.dto.request;

import com.dualedge.career.entity.enums.VerificationStatus;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record VerifyDocumentRequest(
        @NotNull UUID verifierUserId,
        @NotNull VerificationStatus status,
        String rejectionReason
) {
}
