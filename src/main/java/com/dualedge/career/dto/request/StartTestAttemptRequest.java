package com.dualedge.career.dto.request;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record StartTestAttemptRequest(
        @NotNull UUID studentId,
        @NotNull UUID mockTestId
) {
}
