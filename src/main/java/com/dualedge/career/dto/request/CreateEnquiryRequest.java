package com.dualedge.career.dto.request;

import com.dualedge.career.entity.enums.EnquiryType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateEnquiryRequest(
        @NotBlank String studentName,
        @NotBlank String phone,
        String email,
        @NotNull EnquiryType enquiryType,
        String targetExam,
        String targetCollege,
        String targetCourse,
        UUID constituencyId,
        UUID schoolId,
        String source,
        String notes
) {
}
