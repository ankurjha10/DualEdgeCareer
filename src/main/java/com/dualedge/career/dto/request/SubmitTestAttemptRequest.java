package com.dualedge.career.dto.request;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record SubmitTestAttemptRequest(
        @NotNull UUID studentId,
        boolean autoSubmitted
) {
}
