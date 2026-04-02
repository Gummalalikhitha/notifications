package com.app.Notifications.schedular;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class HeartBeatScheduler {

    @Scheduled(fixedRate = 30000)
    public void heartbeat() {

        System.out.println("Heartbeat for SSE connections");

    }

}