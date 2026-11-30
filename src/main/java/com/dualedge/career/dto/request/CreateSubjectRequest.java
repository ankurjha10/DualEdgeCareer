package com.dualedge.career.dto.request;

import jakarta.validation.constraints.NotBlank;

public record CreateSubjectRequest(
        @NotBlank String name,
        String description
) {
}
