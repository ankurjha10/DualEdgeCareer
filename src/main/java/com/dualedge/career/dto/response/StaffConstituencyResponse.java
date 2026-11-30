package com.dualedge.career.dto.response;

import com.dualedge.career.entity.StaffConstituency;

import java.time.Instant;
import java.util.UUID;

public record StaffConstituencyResponse(
        UUID id,
        UUID staffId,
        String staffName,
        UUID constituencyId,
        String constituencyName,
        Boolean canView,
        Boolean canAdd,
        Boolean canEdit,
        Boolean canDelete,
        Boolean canExport,
        Instant assignedAt
) {

    public static StaffConstituencyResponse from(StaffConstituency sc) {
        return new StaffConstituencyResponse(
                sc.getId(),
                sc.getStaff() != null ? sc.getStaff().getId() : null,
                sc.getStaff() != null ? sc.getStaff().getFullName() : null,
                sc.getConstituency() != null ? sc.getConstituency().getId() : null,
                sc.getConstituency() != null ? sc.getConstituency().getName() : null,
                sc.getCanView(),
                sc.getCanAdd(),
                sc.getCanEdit(),
                sc.getCanDelete(),
                sc.getCanExport(),
                sc.getAssignedAt()
        );
    }
}
