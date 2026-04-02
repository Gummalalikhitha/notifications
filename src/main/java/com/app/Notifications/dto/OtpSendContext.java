package com.app.Notifications.dto;

import com.app.Notifications.entity.OtpChannel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OtpSendContext {

    private String email;
    private String phoneNumber;
    private String otp;
    private String otpPurpose;
    private OtpChannel channel;

}