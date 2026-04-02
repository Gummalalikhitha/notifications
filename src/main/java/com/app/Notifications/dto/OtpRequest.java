package com.app.Notifications.dto;

import com.app.Notifications.entity.OtpChannel;
import lombok.Data;

@Data
public class OtpRequest {
    private String email;
    private String phoneNumber;
    private OtpChannel channel;
    private String otpPurpose;
}