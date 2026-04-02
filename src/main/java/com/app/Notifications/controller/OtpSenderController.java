package com.app.Notifications.controller;

import com.app.Notifications.dto.OtpSendContext;
import com.app.Notifications.dto.OtpVerifyRequest;
import com.app.Notifications.service.OtpSenderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/otp")
@RequiredArgsConstructor
public class OtpSenderController {

    private final OtpSenderService otpService;

    @PostMapping("/send")
    public ResponseEntity<?> send(@RequestBody OtpSendContext request) {

        otpService.sendOtp(request);

        return ResponseEntity.ok("OTP sent successfully");
    }

    @PostMapping("/verify")
    public ResponseEntity<?> verify(@RequestBody OtpVerifyRequest request) {

        boolean result = otpService.verify(request);

        return ResponseEntity.ok(result);
    }
//    @GetMapping("/unsubscribe")
//    public String unsubscribe(@RequestParam String email) {
//
//        User user = userRepository.findByEmail(email)
//                .orElseThrow(() -> new RuntimeException("User not found"));
//
//        user.setOtpEnabled(false); // 🔥 IMPORTANT FIELD
//        userRepository.save(user);
//
//        return "You have successfully unsubscribed from OTP emails.";
//    }
}