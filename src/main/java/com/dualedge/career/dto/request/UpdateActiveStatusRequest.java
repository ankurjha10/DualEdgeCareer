package com.dualedge.career.dto.request;

import jakarta.validation.constraints.NotNull;

public record UpdateActiveStatusRequest(@NotNull Boolean isActive) {
}
