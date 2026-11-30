package com.dualedge.career.dto.response;

import com.dualedge.career.entity.CounsellingCase;
import com.dualedge.career.entity.enums.CounsellingStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record CounsellingCaseResponse(
        UUID id,
        UUID studentId,
        UUID counsellingServiceId,
        UUID orderId,
        UUID assignedCounsellorId,
        CounsellingStatus status,
        Integer studentRank,
        BigDecimal studentPercentile,
        String notes,
        Instant createdAt,
        Instant updatedAt
) {

    public static CounsellingCaseResponse from(CounsellingCase cCase) {
        return new CounsellingCaseResponse(
                cCase.getId(),
                cCase.getStudent() != null ? cCase.getStudent().getId() : null,
                cCase.getCounsellingService() != null ? cCase.getCounsellingService().getId() : null,
                cCase.getOrder() != null ? cCase.getOrder().getId() : null,
                cCase.getAssignedCounsellor() != null ? cCase.getAssignedCounsellor().getId() : null,
                cCase.getStatus(),
                cCase.getStudentRank(),
                cCase.getStudentPercentile(),
                cCase.getNotes(),
                cCase.getCreatedAt(),
                cCase.getUpdatedAt()
        );
    }
}
