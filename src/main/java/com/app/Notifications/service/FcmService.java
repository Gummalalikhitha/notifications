package com.app.Notifications.service;

import com.app.Notifications.entity.DeviceToken;
import com.app.Notifications.entity.Notification;
import com.app.Notifications.repository.DeviceTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FcmService {

    private final DeviceTokenRepository repository;

    public void send(Long userId, Notification notification) {

        List<DeviceToken> tokens = repository.findByUserId(userId);

        tokens.forEach(token -> {

            // call firebase SDK here
            System.out.println("Sending push to device: " + token.getDeviceToken());

        });

    }

}