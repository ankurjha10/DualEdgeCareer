package com.dualedge.career.dto.request;

import com.dualedge.career.entity.enums.AdmissionStatus;
import com.dualedge.career.entity.enums.AdmissionType;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record RecordAdmissionRequest(
        @NotNull UUID counsellingCaseId,
        @NotNull UUID collegeId,
        @NotNull UUID courseId,
        @NotNull AdmissionType admissionType,
        @NotNull AdmissionStatus status,
        Integer allotmentRound,
        BigDecimal admissionFee,
        LocalDate admissionDate,
        String notes
) {
}
