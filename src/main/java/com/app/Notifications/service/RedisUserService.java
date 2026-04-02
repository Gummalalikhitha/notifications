package com.app.Notifications.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RedisUserService {

    private final StringRedisTemplate redisTemplate;
    @Value("${notification.consumer.id}")
    private String consumerId;

    private static final String USER_PREFIX = "User";
    private static final String CONSUMER_PREFIX = "Consumer: ";

    public void registerUser(Long userId) {

        String userKey = USER_PREFIX + userId;
        String consumerKey = CONSUMER_PREFIX + consumerId;

        // Map user -> consumer
        redisTemplate.opsForValue().set(userKey, consumerId);

        // Map consumer -> user set
        redisTemplate.opsForSet().add(consumerKey, userId.toString());
    }

    public void removeUser(Long userId) {

        String userKey = USER_PREFIX + userId;
        String consumerKey = CONSUMER_PREFIX + consumerId;

        redisTemplate.delete(userKey);
        redisTemplate.opsForSet().remove(consumerKey, userId.toString());
    }

    public String getUserConsumer(Long userId) {

        return redisTemplate.opsForValue().get(USER_PREFIX + userId);
    }

}