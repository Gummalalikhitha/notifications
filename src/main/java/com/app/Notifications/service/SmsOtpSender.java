package com.app.Notifications.service;

import com.app.Notifications.dto.OtpSendContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.sns.*;
import software.amazon.awssdk.services.sns.model.PublishRequest;

@Component("SMS")
@RequiredArgsConstructor
@Slf4j
public class SmsOtpSender implements OtpSender {

    private final SnsClient snsClient;

    @Override
    public void send(OtpSendContext context) {

        log.info("Sending SMS OTP to {}", context.getPhoneNumber());

        sendBasic(context);
    }

    // 🔹 METHOD 1: BASIC
    public void sendBasic(OtpSendContext context) {
        snsClient.publish(PublishRequest.builder()
                .message("OTP: " + context.getOtp())
                .phoneNumber(context.getPhoneNumber())
                .build());
    }

    // 🔹 METHOD 2: CUSTOM
    public void sendCustom(OtpSendContext context) {
        snsClient.publish(PublishRequest.builder()
                .message("OTP for " + context.getOtpPurpose() + ": " + context.getOtp())
                .phoneNumber(context.getPhoneNumber())
                .build());
    }
}