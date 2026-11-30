package com.dualedge.career.dto.response;

import com.dualedge.career.entity.Constituency;
import com.dualedge.career.entity.enums.ConstituencyType;

import java.time.Instant;
import java.util.UUID;

public record ConstituencyResponse(
        UUID id,
        String name,
        String code,
        ConstituencyType constituencyType,
        String state,
        String district,
        Boolean isActive,
        Instant createdAt
) {

    public static ConstituencyResponse from(Constituency c) {
        return new ConstituencyResponse(
                c.getId(),
                c.getName(),
                c.getCode(),
                c.getConstituencyType(),
                c.getState(),
                c.getDistrict(),
                c.getIsActive(),
                c.getCreatedAt()
        );
    }
}
