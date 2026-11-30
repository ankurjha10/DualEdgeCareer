package com.dualedge.career.dto.response;

import com.dualedge.career.entity.ApplicationService;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ApplicationServiceResponse(
        UUID id,
        String name,
        String serviceCode,
        String description,
        UUID examId,
        BigDecimal baseFee,
        BigDecimal gstPercentage,
        Boolean isActive,
        Instant createdAt,
        Instant updatedAt
) {

    public static ApplicationServiceResponse from(ApplicationService service) {
        return new ApplicationServiceResponse(
                service.getId(),
                service.getName(),
                service.getServiceCode(),
                service.getDescription(),
                service.getExam() != null ? service.getExam().getId() : null,
                service.getBaseFee(),
                service.getGstPercentage(),
                service.getIsActive(),
                service.getCreatedAt(),
                service.getUpdatedAt()
        );
    }
}
