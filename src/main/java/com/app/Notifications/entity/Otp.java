package com.app.Notifications.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "otps")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Otp {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String email;

    private String phoneNumber;

    @Enumerated(EnumType.STRING)
    private OtpChannel otpChannel;

    @ManyToOne
    @JoinColumn(name = "otppurpose_id")
    private OtpPurpose otpPurpose;

    private String otp;

    private int attempts;

    private boolean verified;

    private LocalDateTime createdAt;

    private LocalDateTime expiredAt;

    private LocalDateTime lastSentAt;
}