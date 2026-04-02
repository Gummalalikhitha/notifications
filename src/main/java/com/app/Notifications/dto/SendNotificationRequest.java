package com.app.Notifications.dto;


import com.app.Notifications.entity.Category;
import com.app.Notifications.entity.NotificationType;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SendNotificationRequest {

    private Long senderId;

    private Long receiverId;

    private String title;

//    private Category category;
private String category; // or Long categoryId

//    private NotificationType notificationType;
private String notificationType; // code like ORDER_PLACED

    private String message;

    private String link;

}
