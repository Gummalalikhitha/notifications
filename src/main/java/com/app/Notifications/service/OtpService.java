package com.app.Notifications.service;

import com.app.Notifications.Util.OtpGenerator;
import com.app.Notifications.dto.OtpRequest;
import com.app.Notifications.dto.OtpVerifyRequest;
import com.app.Notifications.entity.Otp;
import com.app.Notifications.entity.OtpChannel;
import com.app.Notifications.entity.OtpPurpose;
import com.app.Notifications.exceptions.OtpException;
import com.app.Notifications.repository.OtpPurposeRepository;
import com.app.Notifications.repository.OtpRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class OtpService {

    private final OtpRepository repository;
    private final OtpGenerator generator;
    private final EmailService emailService;
    private final SmsService smsService;
    private final WhatsappService whatsAppService;
    private final OtpPurposeRepository otpPurposeRepository;

    private static final int MAX_ATTEMPTS = 3;
    private static final int OTP_EXPIRY_MINUTES = 5;
    private static final int RESEND_SECONDS = 30;

    public void sendOtp(OtpRequest request) {

        // ✅ STEP 1: VALIDATION
        if (request.getChannel() == OtpChannel.EMAIL) {

            if (request.getEmail() == null) {
                throw new OtpException("Email is required for EMAIL channel");
            }


        } else if (request.getChannel() == OtpChannel.SMS ||
                request.getChannel() == OtpChannel.WHATSAPP) {

            if (request.getPhoneNumber() == null) {
                throw new OtpException("Phone number is required for SMS/WHATSAPP");
            }

        }

        // ✅ STEP 2: IDENTIFIER (GLOBAL SCOPE)
        String identifier = (request.getChannel() == OtpChannel.EMAIL)
                ? request.getEmail()
                : request.getPhoneNumber();

        Otp otp;
        OtpPurpose purpose = otpPurposeRepository
                .findByName(request.getOtpPurpose().toUpperCase())
                .orElseThrow(() ->
                        new OtpException("Invalid OTP purpose: " + request.getOtpPurpose()));

        // ✅ STEP 3: FETCH EXISTING OTP
        if (request.getChannel() == OtpChannel.EMAIL) {

            otp = repository
                    .findByEmailAndOtpPurposeAndOtpChannel(
                            request.getEmail(),
                            purpose,
                            OtpChannel.EMAIL
                    )
                    .orElse(null);

        } else {

            otp = repository
                    .findByPhoneNumberAndOtpPurposeAndOtpChannel(
                            request.getPhoneNumber(),
                            purpose,
                            request.getChannel()
                    )
                    .orElse(null);
        }

        // 🔴 STEP 4: RESEND COOLDOWN CHECK
        if (otp != null &&
                otp.getLastSentAt() != null &&
                otp.getLastSentAt().plusSeconds(RESEND_SECONDS).isAfter(LocalDateTime.now())) {

            throw new OtpException("Please wait before requesting new OTP");
        }

        // ✅ STEP 5: GENERATE OTP
        String otpValue = generator.generate();

        if (otp == null) {
            // 🆕 CREATE NEW
            otp = new Otp();
            otp.setOtpPurpose(purpose);
            otp.setOtpChannel(request.getChannel());
            otp.setAttempts(0);

            log.info("Creating new OTP record for {}", identifier);

        } else {
            // 🔄 UPDATE EXISTING
            otp.setAttempts(0);
            otp.setVerified(false);

            log.info("Updating existing OTP record for {}", identifier);
        }

        // ✅ STEP 6: SET IDENTIFIER (STRICT NULL CONTROL)
        if (request.getChannel() == OtpChannel.EMAIL) {
            otp.setEmail(request.getEmail());
            otp.setPhoneNumber(null);
        } else {
            otp.setPhoneNumber(request.getPhoneNumber());
            otp.setEmail(null);
        }

        // ✅ STEP 7: SET OTP DATA
        otp.setOtp(otpValue);
        otp.setCreatedAt(LocalDateTime.now());
        otp.setExpiredAt(LocalDateTime.now().plusMinutes(OTP_EXPIRY_MINUTES));
        otp.setLastSentAt(LocalDateTime.now());

        repository.save(otp);

        // ✅ STEP 8: SEND OTP
        send(request.getChannel(), identifier, otpValue);

        log.info("OTP sent to {} via {}", identifier, request.getChannel());
    }
    public boolean verify(OtpVerifyRequest request) {
        boolean isPhone = request.getIdentifier() != null && request.getIdentifier().matches("^\\+?[0-9]{10,13}$");
        boolean isEmail = request.getIdentifier() != null && request.getIdentifier().matches("^[A-Za-z0-9+_.-]+@(.+)$");

        if (request.getChannel() == OtpChannel.EMAIL && !isEmail) {
            throw new OtpException("Invalid email for EMAIL channel..Enter your Email");
        }
        if ((request.getChannel() == OtpChannel.SMS || request.getChannel() == OtpChannel.WHATSAPP) && !isPhone) {
            throw new OtpException("Invalid phone number for SMS/WHATSAPP channel....Enter your Phone Number");
        }
        OtpPurpose purpose = otpPurposeRepository
                .findByName(request.getOtpPurpose().toUpperCase())
                .orElseThrow(() ->
                        new OtpException("Invalid OTP purpose: " + request.getOtpPurpose()));
        Otp otp;
        log.info("OTP sent to {} via {}", request.getIdentifier());
        log.info("OTP sent to {} via {}", purpose);

        switch (request.getChannel()) {

            case SMS -> otp = repository
                    .findTopByPhoneNumberAndOtpPurposeAndOtpChannelOrderByCreatedAtDesc(
                            request.getIdentifier(),
                            purpose,
                            OtpChannel.SMS
                    )
                    .orElseThrow(() -> new OtpException("OTP not found"));

            case EMAIL -> otp = repository
                    .findTopByEmailAndOtpPurposeAndOtpChannelOrderByCreatedAtDesc(
                            request.getIdentifier(),
                            purpose,
                            OtpChannel.EMAIL
                    )
                    .orElseThrow(() -> new OtpException("OTP not found"));

            case WHATSAPP -> otp = repository
                    .findTopByPhoneNumberAndOtpPurposeAndOtpChannelOrderByCreatedAtDesc(
                            request.getIdentifier(),
                            purpose,
                            OtpChannel.WHATSAPP
                    )
                    .orElseThrow(() -> new OtpException("OTP not found"));

            default -> throw new OtpException("Invalid channel");
        }
        if (request.getOtp() == null) {
            throw new OtpException("OTP is required");
        }

        if (otp.isVerified()) {
            throw new OtpException("OTP already verified");
        }

        if (otp.getExpiredAt().isBefore(LocalDateTime.now())) {
            throw new OtpException("OTP expired");
        }

        if (otp.getAttempts() >= MAX_ATTEMPTS) {
            throw new OtpException("Max attempts exceeded....Get a new Otp");
        }

        if (!otp.getOtp().equals(request.getOtp())) {
            otp.setAttempts(otp.getAttempts() + 1);
            repository.save(otp);
            log.info("Incoming OTP: {}", request.getOtp());
            log.info("Stored OTP: {}", otp.getOtp());
            throw new OtpException("Invalid OTP");
        }

        otp.setVerified(true);
        repository.save(otp);

        return true;
    }
    private void send(OtpChannel channel, String to, String otp) {

        switch (channel) {
            case EMAIL -> emailService.sendOtpEmail(to, otp);
            case SMS -> smsService.sendOtpSms(to, otp);
            case WHATSAPP -> whatsAppService.sendOtp(to, otp);
        }
    }
}
