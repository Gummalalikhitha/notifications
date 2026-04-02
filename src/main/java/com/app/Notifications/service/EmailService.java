package com.app.Notifications.service;

import com.app.Notifications.exceptions.OtpException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String senderEmail;

    public void sendOtpEmail(String to, String otp) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setFrom(senderEmail); // ✅ Sender ID configured
            helper.setTo(to);
            helper.setSubject("Your OTP Code");

            String content = "<h3>Your OTP is: " + otp + "</h3>" +
                    "<p>This OTP is valid for 5 minutes.</p>";

            helper.setText(content, true);

            mailSender.send(message);

            logger.info("OTP email sent successfully to {}", to);

        } catch (MessagingException e) {
            logger.error("Failed to send OTP email to {}", to, e);
            throw new RuntimeException("Email sending failed");
        }
    }
}