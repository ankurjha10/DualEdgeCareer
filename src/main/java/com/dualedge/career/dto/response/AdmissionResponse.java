package com.dualedge.career.dto.response;

import com.dualedge.career.entity.Admission;
import com.dualedge.career.entity.enums.AdmissionStatus;
import com.dualedge.career.entity.enums.AdmissionType;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record AdmissionResponse(
        UUID id,
        UUID counsellingCaseId,
        UUID collegeId,
        UUID courseId,
        AdmissionType admissionType,
        AdmissionStatus status,
        Integer allotmentRound,
        BigDecimal admissionFee,
        LocalDate admissionDate,
        String notes,
        Instant createdAt,
        Instant updatedAt
) {

    public static AdmissionResponse from(Admission admission) {
        return new AdmissionResponse(
                admission.getId(),
                admission.getCounsellingCase() != null ? admission.getCounsellingCase().getId() : null,
                admission.getCollege() != null ? admission.getCollege().getId() : null,
                admission.getCourse() != null ? admission.getCourse().getId() : null,
                admission.getAdmissionType(),
                admission.getStatus(),
                admission.getAllotmentRound(),
                admission.getAdmissionFee(),
                admission.getAdmissionDate(),
                admission.getNotes(),
                admission.getCreatedAt(),
                admission.getUpdatedAt()
        );
    }
}
