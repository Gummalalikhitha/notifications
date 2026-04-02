package com.app.Notifications.service;
import com.app.Notifications.dto.OtpSendContext;

public interface OtpSender {

    void send(OtpSendContext context);
}