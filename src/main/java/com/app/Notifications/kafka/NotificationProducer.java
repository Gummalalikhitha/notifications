package com.app.Notifications.kafka;

import com.app.Notifications.dto.NotificationEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NotificationProducer {

    private final KafkaTemplate<String, NotificationEvent> kafkaTemplate;

    public void send(NotificationEvent event) {
//
//        kafkaTemplate.send("notification-events", event.getReceiverId().toString(), event);
        kafkaTemplate.send("notification-events",
                event.getReceiverId().toString(),
                event
        ).whenComplete((result, ex) -> {
            if (ex != null) {
                System.out.println("Kafka send failed: " + ex.getMessage());
            }
        });
    }
}