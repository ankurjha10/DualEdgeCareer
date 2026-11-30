package com.dualedge.career.dto.request;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record AttachDocumentRequest(
        @NotNull UUID documentId,
        boolean isRequired
) {
}
