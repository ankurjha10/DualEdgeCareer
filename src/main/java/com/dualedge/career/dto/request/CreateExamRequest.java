package com.dualedge.career.dto.request;

import jakarta.validation.constraints.NotBlank;

public record CreateExamRequest(
        @NotBlank String name,
        String code,
        String description
) {
}
