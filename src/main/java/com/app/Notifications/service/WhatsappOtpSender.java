package com.app.Notifications.service;


import com.app.Notifications.dto.OtpSendContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component("WHATSAPP")
@RequiredArgsConstructor
@Slf4j
public class WhatsappOtpSender implements OtpSender {

    @Value("${whatsapp.meta.token}")
    private String token;

    @Value("${whatsapp.meta.phoneNumberId}")
    private String phoneId;

    private final RestTemplate restTemplate = new RestTemplate();
    @Override
    public void send(
            OtpSendContext context
    ) {

        String url =
                "https://graph.facebook.com/v19.0/"
                        + phoneId
                        + "/messages";

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);

        String payload = """
        {
          "messaging_product": "whatsapp",
          "to": "%s",
          "type": "text",
          "text": {
            "body": "Hello User 👋\\n\\nYour otp is #%s valid for 5 mins.\\n\\n Don't share to anyone"
          }
        }
        """.formatted(
                context.getPhoneNumber(),
                context.getOtp()
        );

        HttpEntity<String> request = new HttpEntity<>(payload, headers);
        ResponseEntity<String> response =
                restTemplate.postForEntity(url, request, String.class);

        System.out.println("WhatsApp Status: " + response.getStatusCode());
        System.out.println("WhatsApp Response: " + response.getBody());
    }
}