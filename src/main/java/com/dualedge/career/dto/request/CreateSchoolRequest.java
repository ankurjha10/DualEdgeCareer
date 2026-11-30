package com.dualedge.career.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateSchoolRequest(
        @NotBlank String name,
        String code,
        @NotNull UUID constituencyId,
        String board,
        String address,
        String contactPerson,
        String contactPhone,
        String contactEmail
) {
}
