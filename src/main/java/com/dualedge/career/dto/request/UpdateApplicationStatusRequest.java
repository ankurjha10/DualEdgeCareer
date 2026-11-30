package com.dualedge.career.dto.request;

import com.dualedge.career.entity.enums.ApplicationStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateApplicationStatusRequest(
        @NotNull ApplicationStatus status,
        String applicationNumber,
        String remarks
) {
}
