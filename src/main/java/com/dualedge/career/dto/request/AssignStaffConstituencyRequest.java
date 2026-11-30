package com.dualedge.career.dto.request;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record AssignStaffConstituencyRequest(
        @NotNull UUID staffId,
        @NotNull UUID constituencyId,
        Boolean canView,
        Boolean canAdd,
        Boolean canEdit,
        Boolean canDelete,
        Boolean canExport
) {
}
