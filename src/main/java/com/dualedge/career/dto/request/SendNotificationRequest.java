package com.dualedge.career.dto.request;

import com.dualedge.career.entity.enums.NotificationType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record SendNotificationRequest(
        @NotNull UUID userId,
        @NotBlank String title,
        @NotBlank String message,
        @NotNull NotificationType notificationType,
        String referenceType,
        UUID referenceId
) {
}
