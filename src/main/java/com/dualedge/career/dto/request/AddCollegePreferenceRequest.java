package com.dualedge.career.dto.request;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record AddCollegePreferenceRequest(
        @NotNull UUID collegeId,
        @NotNull UUID courseId,
        @NotNull Integer preferenceOrder
) {
}
