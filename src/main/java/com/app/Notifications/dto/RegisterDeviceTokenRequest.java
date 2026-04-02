package com.app.Notifications.dto;


import com.app.Notifications.entity.DeviceType;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegisterDeviceTokenRequest {

    private Long userId;

    private String deviceToken;

    private DeviceType deviceType;

}