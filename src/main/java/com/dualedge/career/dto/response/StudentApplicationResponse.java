package com.dualedge.career.dto.response;

import com.dualedge.career.entity.StudentApplication;
import com.dualedge.career.entity.enums.ApplicationStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record StudentApplicationResponse(
        UUID id,
        UUID studentId,
        UUID applicationServiceId,
        UUID orderId,
        String applicationNumber,
        String examSession,
        ApplicationStatus status,
        BigDecimal serviceFee,
        BigDecimal gstAmount,
        BigDecimal totalAmount,
        UUID assignedStaffId,
        String remarks,
        Instant submittedAt,
        Instant createdAt,
        Instant updatedAt
) {

    public static StudentApplicationResponse from(StudentApplication application) {
        return new StudentApplicationResponse(
                application.getId(),
                application.getStudent() != null ? application.getStudent().getId() : null,
                application.getApplicationService() != null ? application.getApplicationService().getId() : null,
                application.getOrder() != null ? application.getOrder().getId() : null,
                application.getApplicationNumber(),
                application.getExamSession(),
                application.getStatus(),
                application.getServiceFee(),
                application.getGstAmount(),
                application.getTotalAmount(),
                application.getAssignedStaff() != null ? application.getAssignedStaff().getId() : null,
                application.getRemarks(),
                application.getSubmittedAt(),
                application.getCreatedAt(),
                application.getUpdatedAt()
        );
    }
}
