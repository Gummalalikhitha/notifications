package com.app.Notifications.controller;


import com.app.Notifications.entity.Category;
import com.app.Notifications.entity.NotificationType;
import com.app.Notifications.entity.OtpPurpose;
import com.app.Notifications.repository.CategoryRepository;
import com.app.Notifications.repository.NotificationtypeRepository;
import com.app.Notifications.repository.OtpPurposeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class DynamicController {
    private final CategoryRepository categoryRepository;
    private final NotificationtypeRepository notificationtypeRepository;
    private final OtpPurposeRepository otpPurposeRepository;

    @PostMapping("/categories")
    public ResponseEntity<Category> createCategory(@RequestBody Category request) {

        Category category = Category.builder()
                .name(request.getName().toUpperCase()) // normalize
                .build();

        return ResponseEntity.ok(categoryRepository.save(category));
    }
    @PostMapping("/notificationtypes")
    public ResponseEntity<NotificationType> createNotificationtype(@RequestBody NotificationType request) {

        NotificationType notificationType = NotificationType.builder()
                .name(request.getName().toUpperCase()) // normalize
                .build();

        return ResponseEntity.ok(notificationtypeRepository.save(notificationType));
    }
    @PostMapping("/otppurpose")
    public ResponseEntity<OtpPurpose> createOtpPurpose(@RequestBody OtpPurpose request) {

        OtpPurpose otpPurpose = OtpPurpose.builder()
                .name(request.getName().toUpperCase()) // normalize
                .build();

        return ResponseEntity.ok(otpPurposeRepository.save(otpPurpose));
    }
}