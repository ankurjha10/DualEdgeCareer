package com.dualedge.career.dto.request;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateCounsellingCaseRequest(
        @NotNull UUID studentId,
        @NotNull UUID counsellingServiceId,
        Integer studentRank,
        BigDecimal studentPercentile,
        String notes
) {
}
