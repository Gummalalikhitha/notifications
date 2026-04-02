package com.app.Notifications.service;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
@RequiredArgsConstructor
public class WhatsappService {
    @Value("${whatsapp.meta.token}")
    private String accessToken;

    @Value("${whatsapp.meta.phoneNumberId}")
    private String phoneNumberId;

    private final RestTemplate restTemplate = new RestTemplate();

    public void sendOtp(
            String phoneNumber,
            String otp
    ) {

        String url =
                "https://graph.facebook.com/v19.0/"
                        + phoneNumberId
                        + "/messages";

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);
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
                phoneNumber,
                otp
        );

        HttpEntity<String> request = new HttpEntity<>(payload, headers);
        ResponseEntity<String> response =
                restTemplate.postForEntity(url, request, String.class);

        System.out.println("WhatsApp Status: " + response.getStatusCode());
        System.out.println("WhatsApp Response: " + response.getBody());
    }
}