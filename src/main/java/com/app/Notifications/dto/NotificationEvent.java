package com.app.Notifications.dto;

import com.app.Notifications.entity.Category;
import com.app.Notifications.entity.NotificationStatus;
import com.app.Notifications.entity.NotificationType;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationEvent {

    private Long senderId;

    private Long receiverId;

    private String title;
    private String category;
    //    private Category category;
    private String notificationType;
    //    private NotificationType notificationType;
    private String message;
    private String link;
}