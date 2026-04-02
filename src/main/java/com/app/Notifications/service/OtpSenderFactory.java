package com.app.Notifications.service;
import com.app.Notifications.entity.OtpChannel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class OtpSenderFactory {

    private final Map<String, OtpSender> senderMap;

    public OtpSender getSender(OtpChannel channel) {

        OtpSender sender = senderMap.get(channel.name());

        if (sender == null) {
            throw new IllegalArgumentException("Unsupported channel: " + channel);
        }

        return sender;
    }
}