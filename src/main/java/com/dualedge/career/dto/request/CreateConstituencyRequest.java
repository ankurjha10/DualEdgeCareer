package com.dualedge.career.dto.request;

import com.dualedge.career.entity.enums.ConstituencyType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateConstituencyRequest(
        @NotBlank String name,
        @NotBlank String code,
        @NotNull ConstituencyType constituencyType,
        String state,
        String district
) {
}
