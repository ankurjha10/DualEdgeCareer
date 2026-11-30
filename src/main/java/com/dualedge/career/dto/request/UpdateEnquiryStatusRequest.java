package com.dualedge.career.dto.request;

import com.dualedge.career.entity.enums.EnquiryStatus;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record UpdateEnquiryStatusRequest(
        @NotNull EnquiryStatus status,
        UUID assignedStaffId,
        String notes
) {
}
