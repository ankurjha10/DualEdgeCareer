package com.dualedge.career.dto.response;

import com.dualedge.career.entity.Enquiry;
import com.dualedge.career.entity.enums.EnquiryStatus;
import com.dualedge.career.entity.enums.EnquiryType;

import java.time.Instant;
import java.util.UUID;

public record EnquiryResponse(
        UUID id,
        String studentName,
        String phone,
        String email,
        EnquiryType enquiryType,
        String targetExam,
        String targetCollege,
        String targetCourse,
        UUID constituencyId,
        String constituencyName,
        UUID schoolId,
        String schoolName,
        UUID assignedStaffId,
        String assignedStaffName,
        EnquiryStatus status,
        String source,
        String notes,
        Instant createdAt,
        Instant updatedAt
) {

    public static EnquiryResponse from(Enquiry e) {
        return new EnquiryResponse(
                e.getId(),
                e.getStudentName(),
                e.getPhone(),
                e.getEmail(),
                e.getEnquiryType(),
                e.getTargetExam(),
                e.getTargetCollege(),
                e.getTargetCourse(),
                e.getConstituency() != null ? e.getConstituency().getId() : null,
                e.getConstituency() != null ? e.getConstituency().getName() : null,
                e.getSchool() != null ? e.getSchool().getId() : null,
                e.getSchool() != null ? e.getSchool().getName() : null,
                e.getAssignedStaff() != null ? e.getAssignedStaff().getId() : null,
                e.getAssignedStaff() != null ? e.getAssignedStaff().getFullName() : null,
                e.getStatus(),
                e.getSource(),
                e.getNotes(),
                e.getCreatedAt(),
                e.getUpdatedAt()
        );
    }
}
