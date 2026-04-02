package com.app.Notifications.repository;

import com.app.Notifications.dto.NotificationResponse;
import com.app.Notifications.entity.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByReceiverIdAndIsDeletedFalseAndIsReadFalse(Long receiverId);
    Page<Notification> findByReceiverIdAndIsDeletedFalse(Long receiverId, Pageable pageable);


    Long countByReceiverIdAndIsReadFalseAndIsDeletedFalse(Long receiverId);
    Page<Notification> findByReceiverIdAndCategoryAndDeletedFalse(
            Long receiverId,
            Enum category,
            Pageable pageable
    );
    Page<Notification> findByIsDeletedFalse(Pageable pageable);
    Page<Notification> findByIsStarredTrueAndIsDeletedFalse(Pageable pageable);
    Page<Notification> findByReceiverIdAndIsStarredTrueAndIsDeletedFalse(Long receiverId, Pageable pageable);
}




