package com.dualedge.career.dto.request;

import com.dualedge.career.entity.enums.AdmissionType;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record RecordAdmissionRequest(
        @NotNull UUID studentId,
        @NotNull UUID collegeId,
        @NotNull UUID courseId,
        @NotNull AdmissionType admissionType,
        BigDecimal admissionFee,
        LocalDate admissionDate,
        UUID assignedStaffId,
        String notes
) {
}
