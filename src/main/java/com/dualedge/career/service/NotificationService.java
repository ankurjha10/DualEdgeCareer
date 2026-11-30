package com.dualedge.career.service;

import com.dualedge.career.entity.Notification;
import com.dualedge.career.entity.enums.NotificationType;

import java.util.List;
import java.util.UUID;

public interface NotificationService {

    Notification sendNotification(
            UUID userId,
            String title,
            String message,
            NotificationType notificationType,
            String referenceType,
            UUID referenceId
    );

    List<Notification> getUserNotifications(UUID userId, boolean unreadOnly);

    long getUnreadCount(UUID userId);

    Notification markAsRead(UUID notificationId, UUID userId);

    void markAllAsRead(UUID userId);
}
