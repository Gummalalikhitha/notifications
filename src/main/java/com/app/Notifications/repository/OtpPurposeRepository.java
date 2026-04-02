
package com.app.Notifications.repository;

import com.app.Notifications.entity.NotificationType;
import com.app.Notifications.entity.OtpPurpose;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OtpPurposeRepository extends JpaRepository<OtpPurpose, Long> {

    Optional<OtpPurpose> findByName(String Name);
}