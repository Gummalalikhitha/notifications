//package com.app.Notifications.controller;
//import com.app.Notifications.dto.NotificationResponse;
//import com.app.Notifications.dto.SendNotificationRequest;
//import com.app.Notifications.entity.Notification;
//import com.app.Notifications.repository.NotificationRepository;
//import com.app.Notifications.service.NotificationService;
//import com.app.Notifications.service.SseService;
//import lombok.RequiredArgsConstructor;
//import org.springframework.data.domain.Page;
//import org.springframework.data.domain.PageRequest;
//import org.springframework.data.domain.Pageable;
//import org.springframework.data.domain.Sort;
//import org.springframework.http.MediaType;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
//
//import java.util.List;
//
//@RestController
//@RequestMapping("/api/notifications")
//@RequiredArgsConstructor
//public class NotificationController {
//
//    private final SseService sseService;
//    private final NotificationService notificationService;
//    private final NotificationRepository notificationRepository;
//
//    @GetMapping(value="/subscribe", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
//    public SseEmitter subscribe(@RequestParam Long userId){
//
//        return sseService.subscribe(userId);
//    }
//    @PostMapping("/unsubscribe")
//    public String unsubscribe(@RequestParam Long userId) {
//        sseService.disconnect(userId);
//
//        return "User unsubscribed successfully";
//    }
//
//
//    @PostMapping("/send")
//    public NotificationResponse send(@RequestBody SendNotificationRequest notification){
//
//        return notificationService.sendNotification(notification);
//    }
//
//    // 3️⃣ get all notifications with pagination
//    @GetMapping
//    public Page<NotificationResponse> getNotifications(
//            @RequestParam Long userId,
//            Pageable pageable){
//
//        return notificationService.getNotifications(userId,pageable);
//    }
//
//    // 4️⃣ unread count
//    @GetMapping("/unread-count")
//    public Long unreadCount(@RequestParam Long userId){
//
//        return notificationService.getUnreadCount(userId);
//    }
//
//    // 5️⃣ mark notification read
//    @PutMapping("/{id}/read")
//    public NotificationResponse markAsRead(@PathVariable Long id){
//
//        return notificationService.markAsRead(id);
//    }
//
//    // 6️⃣ mark all notifications read
//    @PutMapping("/read-all")
//    public String markAllAsRead(@RequestParam Long userId){
//
//        notificationService.markAllAsRead(userId);
//
//        return "All notifications marked as read";
//    }
//
//    // 7️⃣ delete notification
//    @DeleteMapping("/{id}")
//    public String delete(@PathVariable Long id){
//
//        notificationService.deleteNotification(id);
//
//        return "Notification deleted";
//    }
//
//
//    @GetMapping("/all")
//    public Page<NotificationResponse> getAll(
//            @RequestParam(defaultValue = "0") int page,
//            @RequestParam(defaultValue = "20") int size)
//    {
//        Pageable pageable = PageRequest.of(page, size);
//
//        return notificationService.getAllNotifications(pageable);
//    }
//    @GetMapping("/starred")
//    public Page<NotificationResponse> getStarredNotifications(@RequestParam Long userId,Pageable pageable){
//        return notificationService.getStarredNotifications(userId,pageable);
//    }
//
//    @DeleteMapping("/delete-all")
//    public ResponseEntity<String> deleteAllNotifications(@RequestParam Long userId,Pageable pageable){
//        notificationService.deleteAllNotifications(userId,pageable);
//        return ResponseEntity.ok("All notifications deleted successfully");
//    }
//    @PatchMapping("/{id}/star")
//    public ResponseEntity<String> updateStarStatus(
//            @PathVariable Long id,
//            @RequestParam boolean starred) {
//
//        notificationService.updateStarStatus(id, starred);
//
//        return ResponseEntity.ok("Notification star status updated");
//    }
//
//}


package com.app.Notifications.controller;

import com.app.Notifications.dto.NotificationResponse;
import com.app.Notifications.dto.SendNotificationRequest;
import com.app.Notifications.service.NotificationService;
import com.app.Notifications.service.SseService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final SseService sseService;
    private final NotificationService notificationService;

    /**
     * Subscribe for SSE notifications
     */
    @GetMapping(value = "/subscribe", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter subscribe(@RequestParam Long userId) {

        return sseService.subscribe(userId);
    }

    /**
     * Unsubscribe SSE
     */
    @PostMapping("/unsubscribe")
    public ResponseEntity<String> unsubscribe(@RequestParam Long userId) {

        sseService.disconnect(userId);

        return ResponseEntity.ok("User unsubscribed successfully");
    }

    /**
     * Send notification
     */
    @PostMapping("/send")
    public ResponseEntity<NotificationResponse> sendNotification(
            @RequestBody SendNotificationRequest request) {

        return ResponseEntity.ok(notificationService.sendNotification(request));
    }

    /**
     * Get notifications for user
     */
    @GetMapping
    public ResponseEntity<Page<NotificationResponse>> getNotifications(
            @RequestParam Long userId,
            Pageable pageable) {

        return ResponseEntity.ok(notificationService.getNotifications(userId, pageable));
    }

    /**
     * Unread count
     */
    @GetMapping("/unread-count")
    public ResponseEntity<Long> unreadCount(@RequestParam Long userId) {

        return ResponseEntity.ok(notificationService.getUnreadCount(userId));
    }

    /**
     * Mark single notification as read
     */
    @PutMapping("/{id}/read")
    public ResponseEntity<NotificationResponse> markAsRead(@PathVariable Long id) {

        return ResponseEntity.ok(notificationService.markAsRead(id));
    }

    /**
     * Mark all notifications as read
     */
    @PutMapping("/read-all")
    public ResponseEntity<String> markAllAsRead(@RequestParam Long userId) {

        notificationService.markAllAsRead(userId);

        return ResponseEntity.ok("All notifications marked as read");
    }

    /**
     * Delete notification
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteNotification(@PathVariable Long id) {

        notificationService.deleteNotification(id);

        return ResponseEntity.ok("Notification deleted");
    }

    /**
     * Get all notifications (Admin)
     */
    @GetMapping("/all")
    public ResponseEntity<Page<NotificationResponse>> getAllNotifications(Pageable pageable) {

        return ResponseEntity.ok(notificationService.getAllNotifications(pageable));
    }

    /**
     * Get starred notifications
     */
    @GetMapping("/starred")
    public ResponseEntity<Page<NotificationResponse>> getStarredNotifications(
            @RequestParam Long userId,
            Pageable pageable) {

        return ResponseEntity.ok(notificationService.getStarredNotifications(userId, pageable));
    }

    /**
     * Delete all notifications for a user
     */
    @DeleteMapping("/delete-all")
    public ResponseEntity<String> deleteAllNotifications(
            @RequestParam Long userId,
            Pageable pageable) {

        notificationService.deleteAllNotifications(userId, pageable);

        return ResponseEntity.ok("All notifications deleted successfully");
    }

    /**
     * Update star status
     */
    @PatchMapping("/{id}/star")
    public ResponseEntity<String> updateStarStatus(
            @PathVariable Long id,
            @RequestParam boolean starred) {

        notificationService.updateStarStatus(id, starred);

        return ResponseEntity.ok("Notification star status updated");
    }
}