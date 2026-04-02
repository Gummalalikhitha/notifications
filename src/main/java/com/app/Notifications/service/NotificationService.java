//package com.app.Notifications.service;
//
//import com.app.Notifications.dto.NotificationEvent;
//import com.app.Notifications.dto.NotificationResponse;
//import com.app.Notifications.dto.SendNotificationRequest;
//import com.app.Notifications.entity.Notification;
//import com.app.Notifications.entity.NotificationStatus;
//import com.app.Notifications.repository.NotificationRepository;
//import jakarta.transaction.Transactional;
//import lombok.RequiredArgsConstructor;
//import org.springframework.data.domain.Page;
//import org.springframework.data.domain.Pageable;
//import org.springframework.stereotype.Service;
//
//import java.time.LocalDateTime;
//import java.util.List;
//
//@Service
//@RequiredArgsConstructor
//public class NotificationService {
//
//    private final NotificationRepository repository;
//    private final SseService sseService;
//    private final FcmService fcmService;
//
//    public void processNotification(NotificationEvent event) {
//
//        Notification notification = Notification.builder()
//                .senderId(event.getSenderId())
//                .receiverId(event.getReceiverId())
//                .title(event.getTitle())
//                .category(event.getCategory())
//                .notificationType(event.getNotificationType())
//                .message(event.getMessage())
//                .link(event.getLink())
//                .isRead(false)
//                .isStarred(false)
//                .isDeleted(false)
//                .createdAt(LocalDateTime.now())
//                .build();
//
//        repository.save(notification);
//
//        sseService.send(event.getReceiverId(), notification);
//
//        fcmService.send(event.getReceiverId(), notification);
//    }
//    public NotificationResponse sendNotification(SendNotificationRequest request){
//
//        Notification notification = Notification.builder()
//                .senderId(request.getSenderId())
//                .receiverId(request.getReceiverId())
//                .title(request.getTitle())
//                .message(request.getMessage())
//                .category(request.getCategory())
//                .notificationType(request.getNotificationType())
//                .notificationStatus(NotificationStatus.SENT)
//                .link(request.getLink())
//                .isRead(false)
//                .isStarred(false)
//                .isDeleted(false)
//                .createdAt(LocalDateTime.now())
//                .build();
//
//        Notification saved = repository.save(notification);
//
//        // Push to SSE subscriber
//        sseService.send(saved.getReceiverId(), saved);
//
//        return mapToResponse(saved);
//    }
//
//    public Page<NotificationResponse> getNotifications(Long userId, Pageable pageable) {
//
//        Page<Notification> notifications =
//                repository.findByReceiverIdAndIsDeletedFalse(userId, pageable);
//
//        return notifications.map(this::mapToResponse);
//    }
//    public Long getUnreadCount(Long userId){
//
//        return repository.countByReceiverIdAndIsReadFalseAndIsDeletedFalse(userId);
//    }
//
//    public NotificationResponse markAsRead(Long id){
//
//        Notification notification = repository.findById(id)
//                .orElseThrow();
//
//        notification.setRead(true);
//        notification.setReadAt(LocalDateTime.now());
//        Notification saved = repository.save(notification);
//        return mapToResponse(saved);
//    }
//
//    public void markAllAsRead(Long userId){
//
//        Page<Notification> notifications =
//                repository.findByReceiverIdAndIsDeletedFalse(userId, Pageable.unpaged());
//
//        notifications.forEach(n -> {
//            n.setRead(true);
//            n.setReadAt(LocalDateTime.now());
//        });
//
//        repository.saveAll(notifications.getContent());
//    }
//
//    public void deleteNotification(Long id){
//
//        Notification notification = repository.findById(id)
//                .orElseThrow();
//
//        notification.setDeleted(true);
//        notification.setDeletedAt(LocalDateTime.now());
//
//        repository.save(notification);
//    }
//    public Page<NotificationResponse> getAllNotifications(Pageable pageable){
//        return repository.findByIsDeletedFalse(pageable)
//                .map(this::mapToResponse);
//    }
//    public Page<NotificationResponse> getStarredNotifications(Long userId,Pageable pageable) {
//
//        return repository
//                .findByReceiverIdAndIsStarredTrueAndIsDeletedFalse(userId,pageable)
//                .map(this::mapToResponse);
//    }
//    @Transactional
//    public void deleteAllNotifications(Long userId,Pageable pageable) {
//
//        Page<Notification> notifications =
//                repository.findByReceiverIdAndIsDeletedFalse(userId, pageable);
//
//        notifications.forEach(notification -> notification.setDeleted(true));
//
//        repository.saveAll(notifications);
//    }
//    @Transactional
//    public void updateStarStatus(Long id, boolean starred) {
//
//        Notification notification = repository.findById(id)
//                .orElseThrow(() -> new RuntimeException("Notification not found"));
//
//        notification.setStarred(starred);
//
//        repository.save(notification);
//    }
//
//    private NotificationResponse mapToResponse(Notification notification) {
//
//        return NotificationResponse.builder()
//                .id(notification.getId())
//                .senderId(notification.getSenderId())
//                .receiverId(notification.getReceiverId())
//                .title(notification.getTitle())
//                .category(notification.getCategory())
//                .notificationType(notification.getNotificationType())
//                .notificationStatus(notification.getNotificationStatus())
//                .message(notification.getMessage())
//                .link(notification.getLink())
//                .isRead(notification.isRead())
//                .isDeleted(notification.isDeleted())
//                .isStarred(notification.isStarred())
//                .createdAt(notification.getCreatedAt())
//                .readAt(notification.getReadAt())
//                .build();
//    }
//}



package com.app.Notifications.service;

import com.app.Notifications.dto.NotificationEvent;
import com.app.Notifications.dto.NotificationResponse;
import com.app.Notifications.dto.SendNotificationRequest;
import com.app.Notifications.entity.Category;
import com.app.Notifications.entity.Notification;
import com.app.Notifications.entity.NotificationStatus;
import com.app.Notifications.entity.NotificationType;
import com.app.Notifications.repository.CategoryRepository;
import com.app.Notifications.repository.NotificationRepository;
import com.app.Notifications.repository.NotificationtypeRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository repository;
    private final SseService sseService;
    private final FcmService fcmService;
    private final NotificationtypeRepository notificationtypeRepository;
    private final CategoryRepository categoryRepository;

    /**
     * Process notification coming from Kafka/Event
     */
    public void processNotification(NotificationEvent event) {

        Notification notification = buildNotificationFromEvent(event);

        repository.save(notification);

        pushNotification(notification);
    }

    /**
     * Send notification directly through API
     */
    public NotificationResponse sendNotification(SendNotificationRequest request) {

        Notification notification = buildNotificationFromRequest(request);

        Notification savedNotification = repository.save(notification);

        pushNotification(savedNotification);

        return mapToResponse(savedNotification);
    }

    /**
     * Get notifications for a user
     */
    public Page<NotificationResponse> getNotifications(Long userId, Pageable pageable) {

        return repository
                .findByReceiverIdAndIsDeletedFalse(userId, pageable)
                .map(this::mapToResponse);
    }

    /**
     * Count unread notifications
     */
    public Long getUnreadCount(Long userId) {

        return repository.countByReceiverIdAndIsReadFalseAndIsDeletedFalse(userId);
    }

    /**
     * Mark notification as read
     */
    public NotificationResponse markAsRead(Long id) {

        Notification notification = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification not found"));

        notification.setRead(true);
        notification.setReadAt(LocalDateTime.now());

        return mapToResponse(repository.save(notification));
    }

    /**
     * Mark all notifications as read
     */
    @Transactional
    public void markAllAsRead(Long userId) {

        Page<Notification> notifications =
                repository.findByReceiverIdAndIsDeletedFalse(userId, Pageable.unpaged());

        notifications.forEach(notification -> {
            notification.setRead(true);
            notification.setReadAt(LocalDateTime.now());
        });

        repository.saveAll(notifications.getContent());
    }

    /**
     * Soft delete notification
     */
    public void deleteNotification(Long id) {

        Notification notification = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification not found"));

        notification.setDeleted(true);
        notification.setDeletedAt(LocalDateTime.now());

        repository.save(notification);
    }

    /**
     * Get all notifications (admin usage)
     */
    public Page<NotificationResponse> getAllNotifications(Pageable pageable) {

        return repository.findByIsDeletedFalse(pageable)
                .map(this::mapToResponse);
    }

    /**
     * Get starred notifications
     */
    public Page<NotificationResponse> getStarredNotifications(Long userId, Pageable pageable) {

        return repository
                .findByReceiverIdAndIsStarredTrueAndIsDeletedFalse(userId, pageable)
                .map(this::mapToResponse);
    }

    /**
     * Delete all notifications of a user
     */
    @Transactional
    public void deleteAllNotifications(Long userId, Pageable pageable) {

        Page<Notification> notifications =
                repository.findByReceiverIdAndIsDeletedFalse(userId, pageable);

        notifications.forEach(notification -> notification.setDeleted(true));

        repository.saveAll(notifications.getContent());
    }

    /**
     * Update star status
     */
    @Transactional
    public void updateStarStatus(Long id, boolean starred) {

        Notification notification = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification not found"));

        notification.setStarred(starred);

        repository.save(notification);
    }

    /* ---------------------- PRIVATE METHODS ---------------------- */

    private Notification buildNotificationFromEvent(NotificationEvent event) {
        Category category = categoryRepository
                .findByName(event.getCategory().toUpperCase())
                .orElseThrow(() -> new RuntimeException("Invalid category"));

        NotificationType notificationType = notificationtypeRepository
                .findByName(event.getNotificationType().toUpperCase())
                .orElseThrow(() -> new RuntimeException("Invalid notification type"));

        return Notification.builder()
                .senderId(event.getSenderId())
                .receiverId(event.getReceiverId())
                .title(event.getTitle())
                .category(category)
                .notificationType(notificationType)
                .message(event.getMessage())
                .link(event.getLink())
                .notificationStatus(NotificationStatus.SENT)
                .isRead(false)
                .isStarred(false)
                .isDeleted(false)
                .createdAt(LocalDateTime.now())
                .build();
    }

    private Notification buildNotificationFromRequest(SendNotificationRequest request) {
        Category category = categoryRepository
                .findByName(request.getCategory().toUpperCase())
                .orElseThrow(() ->
                        new RuntimeException("Invalid category: " + request.getCategory()));

        NotificationType notificationType = notificationtypeRepository
                .findByName(request.getNotificationType().toUpperCase())
                .orElseThrow(() ->
                        new RuntimeException("Invalid notification type: " + request.getNotificationType()));

        return Notification.builder()
                .senderId(request.getSenderId())
                .receiverId(request.getReceiverId())
                .title(request.getTitle())
                .message(request.getMessage())
                .category(category)
                .notificationType(notificationType)
                .notificationStatus(NotificationStatus.SENT)
                .link(request.getLink())
                .isRead(false)
                .isStarred(false)
                .isDeleted(false)
                .createdAt(LocalDateTime.now())
                .build();
    }

    private void pushNotification(Notification notification) {

        try {

            sseService.send(notification.getReceiverId(), notification);
            fcmService.send(notification.getReceiverId(), notification);

        } catch (Exception e) {

            log.error("Failed to push notification for user {}", notification.getReceiverId(), e);
        }
    }

    private NotificationResponse mapToResponse(Notification notification) {

        return NotificationResponse.builder()
                .id(notification.getId())
                .senderId(notification.getSenderId())
                .receiverId(notification.getReceiverId())
                .title(notification.getTitle())
                .category(notification.getCategory().getName())
                .notificationType(notification.getNotificationType().getName())
//                .category(notification.getCategory())
//                .notificationType(notification.getNotificationType())
                .notificationStatus(notification.getNotificationStatus())
                .message(notification.getMessage())
                .link(notification.getLink())
                .isRead(notification.isRead())
                .isDeleted(notification.isDeleted())
                .isStarred(notification.isStarred())
                .createdAt(notification.getCreatedAt())
                .readAt(notification.getReadAt())
                .build();
    }
}