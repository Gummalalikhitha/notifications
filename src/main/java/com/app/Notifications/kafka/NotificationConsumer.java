package com.app.Notifications.kafka;

import com.app.Notifications.dto.NotificationEvent;
import com.app.Notifications.entity.Category;
import com.app.Notifications.entity.Notification;
import com.app.Notifications.entity.NotificationType;
import com.app.Notifications.repository.CategoryRepository;
import com.app.Notifications.repository.NotificationRepository;
import com.app.Notifications.repository.NotificationtypeRepository;
import com.app.Notifications.service.NotificationService;
import com.app.Notifications.service.RedisUserService;
import com.app.Notifications.service.SseService;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class NotificationConsumer {

    private final NotificationRepository notificationRepository;
    private final SseService sseService;
    private final RedisUserService presenceService;
    private final NotificationtypeRepository notificationtypeRepository;
    private final CategoryRepository categoryRepository;
    @Value("${notification.consumer.id}")
    private String consumerId;

    @KafkaListener(topics = "notification-events", groupId = "notification-group",concurrency = "3")
    public void consume(NotificationEvent event) {
        // ✅ CONVERT STRING → ENTITY
        Category category = categoryRepository
                .findByName(event.getCategory().toUpperCase())
                .orElseThrow(() ->
                        new RuntimeException("Invalid category: " + event.getCategory()));

        NotificationType notificationType = notificationtypeRepository
                .findByName(event.getNotificationType().toUpperCase())
                .orElseThrow(() ->
                        new RuntimeException("Invalid notification type: " + event.getNotificationType()));

        Notification notification = Notification.builder()
                .receiverId(event.getReceiverId())
                .senderId(event.getSenderId())
                .title(event.getTitle())
                .message(event.getMessage())
                .category(category)
                .notificationType(notificationType)
                .createdAt(LocalDateTime.now())
                .isRead(false)
                .isStarred(false)
                .isDeleted(false)
                .build();

        // 1️⃣ Save to DB (important for offline users)
        Notification savedNotification = notificationRepository.save(notification);
        Long receiverId = event.getReceiverId();

        String assignedConsumer =
                presenceService.getUserConsumer(event.getReceiverId());

        if (consumerId.equals(assignedConsumer)) {

            sseService.send(event.getReceiverId(), savedNotification);
        }

    }
}