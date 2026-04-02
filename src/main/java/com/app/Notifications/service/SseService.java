package com.app.Notifications.service;

import com.app.Notifications.entity.Notification;
import com.app.Notifications.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
@RequiredArgsConstructor
@Service
public class SseService {
private final NotificationRepository notificationRepository;
    private final RedisUserService presenceService;
    private final Map<Long, SseEmitter> emitters = new ConcurrentHashMap<>();

public SseEmitter subscribe(Long userId) {

    SseEmitter emitter = new SseEmitter(0L); // no timeout

    emitters.put(userId, emitter);
    presenceService.registerUser(userId);

    emitter.onCompletion(() -> emitters.remove(userId));
    emitter.onTimeout(() -> emitters.remove(userId));

    try {
        emitter.send(SseEmitter.event()
                .name("connected")
                .data("Subscription successful"));
    } catch (Exception e) {
        emitters.remove(userId);
    }

    // Fetch missed notifications
    List<Notification> missed =
            notificationRepository.findByReceiverIdAndIsDeletedFalseAndIsReadFalse(userId);

    if (!missed.isEmpty()) {
        missed.forEach(notification -> send(userId, notification));
    }

    return emitter;
}
    public void disconnect(Long userId) {

        emitters.remove(userId);

        presenceService.removeUser(userId);
    }


    public void send(Long userId, Notification notification) {

        SseEmitter emitter = emitters.get(userId);

        if (emitter == null) return;

        try {
            emitter.send(SseEmitter.event()
                    .name("notification")
                    .data(notification));

        } catch (Exception e) {
            emitters.remove(userId);
        }
    }
}
