package com.app.Notifications.service;

import com.app.Notifications.entity.DeviceToken;
import com.app.Notifications.repository.DeviceTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DeviceTokenService {

    private final DeviceTokenRepository repository;

    public DeviceToken register(DeviceToken token) {

        return repository.save(token);

    }

}