package com.dualedge.career.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record MockTestQuestionInput(
        @NotNull UUID questionId,
        @NotNull Integer questionNumber,
        String sectionName
) {
}
