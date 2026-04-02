package com.app.Notifications.repository;

import com.app.Notifications.entity.Otp;
import com.app.Notifications.entity.OtpChannel;
import com.app.Notifications.entity.OtpPurpose;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OtpRepository extends JpaRepository<Otp, Long> {

    Optional<Otp> findTopByEmailAndOtpPurposeOrderByCreatedAtDesc(String email, OtpPurpose purpose);

    Optional<Otp> findTopByPhoneNumberAndOtpPurposeOrderByCreatedAtDesc(String phone, OtpPurpose purpose);

    Optional<Otp> findByPhoneNumberAndOtpPurposeAndOtpChannel(
            String PhoneNumber,
            OtpPurpose purpose,
            OtpChannel channel
    );
   Optional<Otp>  findByEmailAndOtpPurposeAndOtpChannel(
           String email,
           OtpPurpose purpose,
           OtpChannel otpChannel);
    Optional<Otp>  findByPhoneNumberAndOtpPurpose(
            String phoneNumber,
            OtpPurpose purpose);
    Optional<Otp> findTopByPhoneNumberAndOtpPurposeAndOtpChannelOrderByCreatedAtDesc(
            String phone,
            OtpPurpose purpose,
            OtpChannel channel
    );

    Optional<Otp> findTopByEmailAndOtpPurposeAndOtpChannelOrderByCreatedAtDesc(
            String email,
            OtpPurpose purpose,
            OtpChannel channel
    );
}