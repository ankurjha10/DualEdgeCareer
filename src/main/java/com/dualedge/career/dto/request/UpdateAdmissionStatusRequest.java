package com.dualedge.career.dto.request;

import com.dualedge.career.entity.enums.AdmissionStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateAdmissionStatusRequest(
        @NotNull AdmissionStatus status,
        String notes
) {
}
