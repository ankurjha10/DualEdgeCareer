package com.dualedge.career.dto.response;

import com.dualedge.career.entity.EnquiryFollowUp;
import com.dualedge.career.entity.enums.EnquiryStatus;

import java.time.Instant;
import java.util.UUID;

public record EnquiryFollowUpResponse(
        UUID id,
        UUID enquiryId,
        String notes,
        Instant followUpDate,
        Instant nextFollowUpDate,
        EnquiryStatus status,
        UUID conductedByStaffId,
        String conductedByStaffName,
        Instant createdAt
) {

    public static EnquiryFollowUpResponse from(EnquiryFollowUp f) {
        return new EnquiryFollowUpResponse(
                f.getId(),
                f.getEnquiry() != null ? f.getEnquiry().getId() : null,
                f.getNotes(),
                f.getFollowUpDate(),
                f.getNextFollowUpDate(),
                f.getStatus(),
                f.getConductedBy() != null ? f.getConductedBy().getId() : null,
                f.getConductedBy() != null ? f.getConductedBy().getFullName() : null,
                f.getCreatedAt()
        );
    }
}
