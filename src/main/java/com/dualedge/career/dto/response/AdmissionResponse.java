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
        UUID studentId,
        String studentName,
        UUID collegeId,
        String collegeName,
        UUID courseId,
        String courseName,
        UUID orderId,
        UUID assignedStaffId,
        String assignedStaffName,
        AdmissionType admissionType,
        AdmissionStatus status,
        BigDecimal admissionFee,
        LocalDate admissionDate,
        String notes,
        Instant createdAt,
        Instant updatedAt
) {

    public static AdmissionResponse from(Admission a) {
        return new AdmissionResponse(
                a.getId(),
                a.getStudent() != null ? a.getStudent().getId() : null,
                a.getStudent() != null && a.getStudent().getUser() != null ? a.getStudent().getUser().getFullName() : null,
                a.getCollege() != null ? a.getCollege().getId() : null,
                a.getCollege() != null ? a.getCollege().getName() : null,
                a.getCourse() != null ? a.getCourse().getId() : null,
                a.getCourse() != null ? a.getCourse().getCourseName() : null,
                a.getOrder() != null ? a.getOrder().getId() : null,
                a.getAssignedStaff() != null ? a.getAssignedStaff().getId() : null,
                a.getAssignedStaff() != null ? a.getAssignedStaff().getFullName() : null,
                a.getAdmissionType(),
                a.getStatus(),
                a.getAdmissionFee(),
                a.getAdmissionDate(),
                a.getNotes(),
                a.getCreatedAt(),
                a.getUpdatedAt()
        );
    }
}
