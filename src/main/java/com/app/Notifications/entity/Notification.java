//package com.app.Notifications.entity;
//
//import jakarta.persistence.*;
//import lombok.*;
//
//import java.time.LocalDateTime;
//import java.util.UUID;
//
//@Entity
//@Table(name = "notifications")
//@Getter
//@Setter
//@Builder
//@NoArgsConstructor
//@AllArgsConstructor
//public class Notification {
//
//    @Id
//    @GeneratedValue
//    private Long id;
//
//    private Long senderId;
//
//    private Long receiverId;
//
//    private String title;
//
//    @Enumerated(EnumType.STRING)
//    private Category category;
//
//    @Enumerated(EnumType.STRING)
//    private NotificationType notificationType;
//
//    @Column(length = 1000)
//    private String message;
//
//    @Enumerated(EnumType.STRING)
//    private NotificationStatus notificationStatus;
//
//    private String link;
//
//    private boolean isRead;
//
//    private boolean isStarred;
//    private boolean isDeleted;
//
//    private LocalDateTime createdAt;
//
//    private LocalDateTime readAt;
//
//    private LocalDateTime deletedAt;
//}

package com.app.Notifications.entity;

import com.app.Notifications.entity.Category;
import com.app.Notifications.entity.NotificationStatus;
import com.app.Notifications.entity.NotificationType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "notifications",
        indexes = {
                @Index(name = "idx_receiver_id", columnList = "receiver_id"),
                @Index(name = "idx_is_read", columnList = "is_read"),
                @Index(name = "idx_created_at", columnList = "created_at")
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "sender_id")
    private Long senderId;

    @Column(name = "receiver_id", nullable = false)
    private Long receiverId;

    @Column(nullable = false)
    private String title;

//    @Enumerated(EnumType.STRING)
//    @Column(nullable = false)
//    private Category category;

    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category category;

//    @Enumerated(EnumType.STRING)
//    @Column(name = "notification_type", nullable = false)
//    private NotificationType notificationType;
    @ManyToOne
    @JoinColumn(name = "notification_type_id")
    private NotificationType notificationType;

    @Column(length = 1000)
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(name = "notification_status")
    private NotificationStatus notificationStatus;

    private String link;

    @Column(name = "is_read")
    private boolean isRead;

    @Column(name = "is_starred")
    private boolean isStarred;

    @Column(name = "is_deleted")
    private boolean isDeleted;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "read_at")
    private LocalDateTime readAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;
}