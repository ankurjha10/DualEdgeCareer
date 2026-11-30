package com.dualedge.career.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CreateCounsellingServiceRequest(
        @NotBlank String name,
        @NotBlank String serviceCode,
        String description,
        @NotNull BigDecimal serviceFee,
        BigDecimal gstPercentage
) {
}
