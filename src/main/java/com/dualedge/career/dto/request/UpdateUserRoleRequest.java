package com.dualedge.career.dto.request;

import com.dualedge.career.entity.enums.UserRole;
import jakarta.validation.constraints.NotNull;

public record UpdateUserRoleRequest(@NotNull UserRole role) {
}
