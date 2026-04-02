package com.app.Notifications.config;


import com.app.Notifications.entity.OtpChannel;
import com.app.Notifications.service.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class OtpSenderConfig {

    @Bean
    public Map<OtpChannel, OtpSender> senderMap(
            EmailOtpSender emailSender,
            SmsOtpSender smsSender,
            WhatsappOtpSender whatsappSender

    ) {
        Map<OtpChannel, OtpSender> map = new HashMap<>();

        map.put(OtpChannel.EMAIL, emailSender);
        map.put(OtpChannel.SMS, smsSender);
         map.put(OtpChannel.WHATSAPP, whatsappSender);

        return map;
    }
}