package com.dualedge.career.dto.request;

import com.dualedge.career.entity.enums.EnquiryStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.UUID;

public record AddEnquiryFollowUpRequest(
        @NotBlank String notes,
        @NotNull Instant followUpDate,
        Instant nextFollowUpDate,
        @NotNull EnquiryStatus status,
        @NotNull UUID conductedByStaffId
) {
}
