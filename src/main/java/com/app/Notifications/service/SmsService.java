package com.app.Notifications.service;

import com.app.Notifications.exceptions.OtpException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sns.model.PublishRequest;

@Service
@RequiredArgsConstructor
public class SmsService {

    private static final Logger logger = LoggerFactory.getLogger(SmsService.class);

    private final SnsClient snsClient;

    public void sendOtpSms(String phoneNumber, String otp) {
        try {
            String message = "Your OTP is: " + otp;

            PublishRequest request = PublishRequest.builder()
                    .message(message)
                    .phoneNumber(phoneNumber) // +91XXXXXXXXXX
                    .build();

            snsClient.publish(request);

            logger.info("SMS sent successfully to {}", phoneNumber);
        } catch (Exception e) {
            logger.error("Failed to send SMS to {}", phoneNumber, e);
            throw new RuntimeException("SMS sending failed");
        }
    }
}

