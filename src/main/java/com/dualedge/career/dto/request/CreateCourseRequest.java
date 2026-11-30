package com.dualedge.career.dto.request;

import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;

public record CreateCourseRequest(
        @NotBlank String courseName,
        @NotBlank String degreeName,
        BigDecimal durationYears
) {
}
