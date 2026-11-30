package com.dualedge.career.dto.response;

import com.dualedge.career.entity.School;

import java.time.Instant;
import java.util.UUID;

public record SchoolResponse(
        UUID id,
        String name,
        String code,
        UUID constituencyId,
        String constituencyName,
        String board,
        String address,
        String contactPerson,
        String contactPhone,
        String contactEmail,
        Boolean isActive,
        Instant createdAt
) {

    public static SchoolResponse from(School s) {
        return new SchoolResponse(
                s.getId(),
                s.getName(),
                s.getCode(),
                s.getConstituency() != null ? s.getConstituency().getId() : null,
                s.getConstituency() != null ? s.getConstituency().getName() : null,
                s.getBoard(),
                s.getAddress(),
                s.getContactPerson(),
                s.getContactPhone(),
                s.getContactEmail(),
                s.getIsActive(),
                s.getCreatedAt()
        );
    }
}
