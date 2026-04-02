package com.app.Notifications.repository;

import com.app.Notifications.entity.NotificationType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface NotificationtypeRepository extends JpaRepository<NotificationType, Long> {

    Optional<NotificationType> findByName(String Name);
}