package com.dualedge.career.dto.response;

import com.dualedge.career.entity.ApplicationDocument;

import java.util.UUID;

public record ApplicationDocumentResponse(
        UUID applicationId,
        UUID documentId,
        Boolean isRequired
) {

    public static ApplicationDocumentResponse from(ApplicationDocument link) {
        return new ApplicationDocumentResponse(
                link.getApplication() != null ? link.getApplication().getId() : null,
                link.getDocument() != null ? link.getDocument().getId() : null,
                link.getIsRequired()
        );
    }
}
