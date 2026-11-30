package com.dualedge.career.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateApplicationServiceRequest(
        UUID examId,
        @NotBlank String name,
        @NotBlank String serviceCode,
        String description,
        @NotNull BigDecimal baseFee,
        @NotNull BigDecimal gstPercentage
) {
}
