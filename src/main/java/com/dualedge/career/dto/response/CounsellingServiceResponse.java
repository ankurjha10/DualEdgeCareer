package com.dualedge.career.dto.response;

import com.dualedge.career.entity.CounsellingService;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record CounsellingServiceResponse(
        UUID id,
        String name,
        String serviceCode,
        String description,
        BigDecimal serviceFee,
        BigDecimal gstPercentage,
        Boolean isActive,
        Instant createdAt,
        Instant updatedAt
) {

    public static CounsellingServiceResponse from(CounsellingService service) {
        return new CounsellingServiceResponse(
                service.getId(),
                service.getName(),
                service.getServiceCode(),
                service.getDescription(),
                service.getServiceFee(),
                service.getGstPercentage(),
                service.getIsActive(),
                service.getCreatedAt(),
                service.getUpdatedAt()
        );
    }
}
