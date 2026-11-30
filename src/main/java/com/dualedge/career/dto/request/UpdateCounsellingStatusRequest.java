package com.dualedge.career.dto.request;

import com.dualedge.career.entity.enums.CounsellingStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateCounsellingStatusRequest(
        @NotNull CounsellingStatus status,
        String notes
) {
}
