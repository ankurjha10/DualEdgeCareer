package com.dualedge.career.dto.request;

import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;

public record AddAcademicRecordRequest(
        @NotBlank String academicLevel,
        String schoolName,
        String boardName,
        Integer passingYear,
        Integer totalMarks,
        Integer obtainedMarks,
        BigDecimal percentage
) {
}
