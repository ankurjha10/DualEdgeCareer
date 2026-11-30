package com.dualedge.career.dto.request;

import jakarta.validation.constraints.NotNull;

import java.util.Set;
import java.util.UUID;

public record SaveAnswerRequest(
        @NotNull UUID questionId,
        UUID selectedOptionId,
        Set<UUID> selectedOptionIds,
        Boolean isMarkedForReview,
        Integer timeSpentSeconds
) {
}
