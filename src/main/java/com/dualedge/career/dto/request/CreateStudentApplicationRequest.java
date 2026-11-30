package com.dualedge.career.dto.request;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateStudentApplicationRequest(
        @NotNull UUID studentId,
        @NotNull UUID applicationServiceId,
        String examSession
) {
}
