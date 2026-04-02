package com.app.Notifications.exceptions;


import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
@ExceptionHandler(OtpException.class)
public ResponseEntity<?> handleOtp(OtpException ex) {
    log.error("OTP ERROR: {}", ex.getMessage());
    return ResponseEntity.badRequest().body(ex.getMessage());
}

@ExceptionHandler(Exception.class)
public ResponseEntity<?> handleGeneral(Exception ex) {
    log.error("ERROR: ", ex);
    return ResponseEntity.internalServerError().body("Internal Server Error");
}
}
