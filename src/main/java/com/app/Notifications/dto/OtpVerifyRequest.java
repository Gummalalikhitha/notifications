package com.app.Notifications.dto;

import com.app.Notifications.entity.OtpChannel;
import com.app.Notifications.entity.OtpPurpose;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OtpVerifyRequest {
    @NotBlank(message = "Phone Number/Email is required")
    private String identifier;
    private String otp;
    private String otpPurpose;
    private OtpChannel channel;
}