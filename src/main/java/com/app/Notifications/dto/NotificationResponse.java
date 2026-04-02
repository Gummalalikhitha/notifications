package com.app.Notifications.dto;

import com.app.Notifications.entity.Category;
import com.app.Notifications.entity.NotificationStatus;
import com.app.Notifications.entity.NotificationType;

import jakarta.persistence.Column;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationResponse {

    private Long id;

    private Long senderId;

    private Long receiverId;

    private String title;

//    private Category category;
private String category; // or Long categoryId

//    private NotificationType notificationType;
    private String notificationType;
    private NotificationStatus notificationStatus;

    private String message;

    private String link;

    private boolean isRead;

    private boolean isStarred;

    private boolean isDeleted;

    private LocalDateTime createdAt;

    private LocalDateTime readAt;

    private LocalDateTime deletedAt;

}

