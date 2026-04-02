package com.app.Notifications.controller;

import com.app.Notifications.Util.OtpGenerator;
import com.app.Notifications.dto.OtpRequest;
import com.app.Notifications.dto.OtpVerifyRequest;
import com.app.Notifications.service.OtpService;
import com.app.Notifications.service.WhatsappService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/otp/manual")
@RequiredArgsConstructor
@Slf4j
public class OtpController {

    private final OtpService otpService;
    private final WhatsappService whatsappService;
    private final OtpGenerator otpGenerator;

    @PostMapping("/send")
    public ResponseEntity<String> send(@RequestBody OtpRequest request) {
        otpService.sendOtp(request);
        return ResponseEntity.ok("OTP sent");
    }

    @PostMapping("/verify")
    public ResponseEntity<?> verify(@RequestBody OtpVerifyRequest request) {
        boolean result = otpService.verify(request);
        return ResponseEntity.ok(result);
    }
    @PostMapping("/send-otp")
    public ResponseEntity<?> sendOtp(@RequestParam String phoneNumber) {

        String otp = otpGenerator.generate();

        whatsappService.sendOtp(phoneNumber, otp);

        return ResponseEntity.ok(Map.of(
                "status", "SUCCESS",
                "message", "OTP sent via WhatsApp"
        ));
    }
}
