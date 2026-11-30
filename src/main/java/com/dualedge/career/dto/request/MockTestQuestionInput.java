package com.dualedge.career.dto.request;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record MockTestQuestionInput(
        @NotNull UUID questionId,
        @NotNull Integer questionNumber,
        String sectionName
) {
}
