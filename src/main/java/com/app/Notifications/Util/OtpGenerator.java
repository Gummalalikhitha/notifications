package com.app.Notifications.Util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;

@Component
public class OtpGenerator {

    private static final Logger logger = LoggerFactory.getLogger(OtpGenerator.class);
    private static final SecureRandom secureRandom = new SecureRandom();
    private static final int OTP_LENGTH = 6;

    public String generate() {
        try {
            int otp = secureRandom.nextInt(900000) + 100000;
            logger.info("Generated OTP successfully");
            return String.valueOf(otp);
        } catch (Exception e) {
            logger.error("Error generating OTP", e);
            throw new RuntimeException("Failed to generate OTP");
        }
    }
}
