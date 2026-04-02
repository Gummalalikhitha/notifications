package com.app.Notifications.service;
import com.app.Notifications.dto.OtpSendContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.*;
import org.springframework.stereotype.Component;

import jakarta.mail.internet.MimeMessage;

@Component("EMAIL")
@RequiredArgsConstructor
@Slf4j
public class EmailOtpSender implements OtpSender {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String sender;

    @Override
    public void send(OtpSendContext context) {

        log.info("Sending EMAIL OTP to {}", context.getEmail());

        // default strategy
//        sendHtml(context);
        sendsubscribe(context);
    }

    // 🔹 METHOD 1: HTML EMAIL
    public void sendHtml(OtpSendContext context) {
        try {
            MimeMessage msg = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(msg, true);

            helper.setFrom(sender);
            helper.setTo(context.getEmail());
            helper.setSubject("OTP Verification");

            String html = "<h3>OTP: " + context.getOtp() + "</h3>" +
                    "<p>This OTP is valid for 5 minutes.</p>";

            helper.setText(html, true);
            mailSender.send(msg);

            log.info("HTML email sent");

        } catch (Exception e) {
            log.error("Email failed", e);
            throw new RuntimeException("Email sending failed");
        }
    }

    // 🔹 METHOD 2: TEXT EMAIL
    public void sendText(OtpSendContext context) {
        try {
            MimeMessage msg = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(msg);

            helper.setFrom(sender);
            helper.setTo(context.getEmail());
            helper.setSubject("OTP");

            helper.setText("OTP: " + context.getOtp());

            mailSender.send(msg);

        } catch (Exception e) {
            throw new RuntimeException("Text email failed");
        }
    }
    public void sendsubscribe(OtpSendContext context) {
        try {
            MimeMessage msg = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(msg, true);

            helper.setFrom(sender);
            helper.setTo(context.getEmail());
            helper.setSubject("OTP Verification");

            // ✅ ADD THIS HEADER
            msg.addHeader("List-Unsubscribe",
"<https://dayschedular.onrender.com>");
//                    "<http://localhost:8087/api/unsubscribe?email=" + context.getEmail() + ">");

//            String unsubscribeUrl = "http://localhost:8087/api/unsubscribe?email=" + context.getEmail();
            String unsubscribeUrl = "https://dayschedular.onrender.com";

            String html = "<h3>OTP: " + context.getOtp() + "</h3>" +
                    "<p>This OTP is valid for 5 minutes.</p>"
                     +
                    "<br><br>" +
                    "<a href='" + unsubscribeUrl + "' " +
                    "style='padding:10px 15px; background:red; color:white; text-decoration:none;'>"
                    + "Unsubscribe</a>";

            helper.setText(html, true);
            mailSender.send(msg);

            log.info("HTML email sent");

        } catch (Exception e) {
            log.error("Email failed", e);
            throw new RuntimeException("Email sending failed");
        }
    }

    public void sendsubscribee(OtpSendContext context) {
        try {
            MimeMessage msg = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(msg, true);

            helper.setFrom(sender);
            helper.setTo(context.getEmail());
            helper.setSubject("OTP Verification");

            // ✅ IMPORTANT: Use PUBLIC URL (NOT localhost)
            String unsubscribeUrl = "https://dayschedular.onrender.com";
            // ✅ HEADERS (THIS CONTROLS GMAIL UI)
            msg.addHeader("List-Unsubscribe",
                    "<mailto:unsubscribe@yourdomain.com>, <" + unsubscribeUrl + ">");
            msg.addHeader("List-Unsubscribe-Post", "List-Unsubscribe=One-Click");

            // ✅ CLEAN EMAIL BODY (NO BUTTON)
            String html =
                    "<div style='font-family:Arial,sans-serif'>" +
                            "<h3>OTP: " + context.getOtp() + "</h3>" +
                            "<p>This OTP is valid for 5 minutes.</p>" +
                            "</div>";

            helper.setText(html, true);

            mailSender.send(msg);

        } catch (Exception e) {
            throw new RuntimeException("Email sending failed", e);
        }
    }

}