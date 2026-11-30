package com.dualedge.career.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateMockTestRequest(
        @NotNull UUID examId,
        @NotBlank String title,
        String description,
        @NotNull Integer durationMinutes,
        @NotNull Integer totalQuestions,
        @NotNull Integer totalMarks,
        @NotNull Boolean isPaid,
        BigDecimal price
) {
}
