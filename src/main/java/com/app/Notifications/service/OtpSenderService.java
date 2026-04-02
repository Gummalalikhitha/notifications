package com.app.Notifications.service;

import com.app.Notifications.Util.OtpGenerator;
import com.app.Notifications.dto.OtpRequest;
import com.app.Notifications.dto.OtpSendContext;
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

@Service
@RequiredArgsConstructor
@Slf4j
public class OtpSenderService {

    private final OtpRepository repository;
    private final OtpGenerator generator;
    private final OtpSenderFactory factory;
    private final OtpPurposeRepository otpPurposeRepository;

    private static final int MAX_ATTEMPTS = 3;
    private static final int OTP_EXPIRY_MINUTES = 5;
    private static final int RESEND_SECONDS = 30;

    // =========================================================
    // 🔹 SEND OTP
    // =========================================================
    public void sendOtp(OtpSendContext request) {

        log.info("Incoming OTP request | channel={} | purpose={}",
                request.getChannel(), request.getOtpPurpose());

        // ✅ STEP 1: VALIDATION (UNCHANGED)
        if (request.getChannel() == OtpChannel.EMAIL) {

            if (request.getEmail() == null) {
                log.error("Email missing for EMAIL channel");
                throw new OtpException("Email is required for EMAIL channel");
            }

        } else if (request.getChannel() == OtpChannel.SMS ||
                request.getChannel() == OtpChannel.WHATSAPP) {

            if (request.getPhoneNumber() == null) {
                log.error("Phone number missing for {}", request.getChannel());
                throw new OtpException("Phone number is required for SMS/WHATSAPP");
            }
        }

        // ✅ STEP 2: IDENTIFIER
        String identifier = (request.getChannel() == OtpChannel.EMAIL)
                ? request.getEmail()
                : request.getPhoneNumber();

        log.info("Resolved identifier={}", identifier);

        // ✅ STEP 3: PURPOSE FETCH
        OtpPurpose purpose = otpPurposeRepository
                .findByName(request.getOtpPurpose().toUpperCase())
                .orElseThrow(() -> {
                    log.error("Invalid OTP purpose={}", request.getOtpPurpose());
                    return new OtpException("Invalid OTP purpose: " + request.getOtpPurpose());
                });

        Otp otp;

        // ✅ STEP 4: FETCH EXISTING OTP (UNCHANGED)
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

        // 🔴 STEP 5: RESEND COOLDOWN (UNCHANGED)
        if (otp != null &&
                otp.getLastSentAt() != null &&
                otp.getLastSentAt().plusSeconds(RESEND_SECONDS).isAfter(LocalDateTime.now())) {

            log.warn("Resend blocked for identifier={}", identifier);
            throw new OtpException("Please wait before requesting new OTP");
        }

        // ✅ STEP 6: GENERATE OTP
        String otpValue = generator.generate();

        if (otp == null) {
            otp = new Otp();
            otp.setOtpPurpose(purpose);
            otp.setOtpChannel(request.getChannel());
            otp.setAttempts(0);

            log.info("Creating new OTP record for {}", identifier);

        } else {
            otp.setAttempts(0);
            otp.setVerified(false);

            log.info("Updating existing OTP record for {}", identifier);
        }

        // ✅ STEP 7: IDENTIFIER SET (STRICT NULL CONTROL)
        if (request.getChannel() == OtpChannel.EMAIL) {
            otp.setEmail(request.getEmail());
            otp.setPhoneNumber(null);
        } else {
            otp.setPhoneNumber(request.getPhoneNumber());
            otp.setEmail(null);
        }

        // ✅ STEP 8: OTP META DATA
        otp.setOtp(otpValue);
        otp.setCreatedAt(LocalDateTime.now());
        otp.setExpiredAt(LocalDateTime.now().plusMinutes(OTP_EXPIRY_MINUTES));
        otp.setLastSentAt(LocalDateTime.now());

        repository.save(otp);

        // ✅ STEP 9: FACTORY CALL (ONLY CHANGE)
        sendViaFactory(request, otpValue);

        log.info("OTP dispatched successfully | identifier={} | channel={}",
                identifier, request.getChannel());
    }

    // =========================================================
    // 🔹 VERIFY OTP (UNCHANGED LOGIC)
    // =========================================================
    public boolean verify(OtpVerifyRequest request) {

        log.info("Verifying OTP | identifier={} | channel={}",
                request.getIdentifier(), request.getChannel());

        boolean isPhone = request.getIdentifier() != null &&
                request.getIdentifier().matches("^\\+?[0-9]{10,13}$");

        boolean isEmail = request.getIdentifier() != null &&
                request.getIdentifier().matches("^[A-Za-z0-9+_.-]+@(.+)$");

        // ✅ VALIDATION (UNCHANGED)
        if (request.getChannel() == OtpChannel.EMAIL && !isEmail) {
            log.error("Invalid email format={}", request.getIdentifier());
            throw new OtpException("Invalid email for EMAIL channel..Enter your Email");
        }

        if ((request.getChannel() == OtpChannel.SMS ||
                request.getChannel() == OtpChannel.WHATSAPP) && !isPhone) {

            log.error("Invalid phone number={}", request.getIdentifier());
            throw new OtpException("Invalid phone number for SMS/WHATSAPP channel....Enter your Phone Number");
        }

        OtpPurpose purpose = otpPurposeRepository
                .findByName(request.getOtpPurpose().toUpperCase())
                .orElseThrow(() -> {
                    log.error("Invalid purpose={}", request.getOtpPurpose());
                    return new OtpException("Invalid OTP purpose: " + request.getOtpPurpose());
                });

        Otp otp;

        // ✅ FETCH OTP (UNCHANGED SWITCH)
        switch (request.getChannel()) {

            case SMS -> otp = repository
                    .findTopByPhoneNumberAndOtpPurposeAndOtpChannelOrderByCreatedAtDesc(
                            request.getIdentifier(), purpose, OtpChannel.SMS)
                    .orElseThrow(() -> new OtpException("OTP not found"));

            case EMAIL -> otp = repository
                    .findTopByEmailAndOtpPurposeAndOtpChannelOrderByCreatedAtDesc(
                            request.getIdentifier(), purpose, OtpChannel.EMAIL)
                    .orElseThrow(() -> new OtpException("OTP not found"));

            case WHATSAPP -> otp = repository
                    .findTopByPhoneNumberAndOtpPurposeAndOtpChannelOrderByCreatedAtDesc(
                            request.getIdentifier(), purpose, OtpChannel.WHATSAPP)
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

            log.warn("Invalid OTP | incoming={} | stored={}",
                    request.getOtp(), otp.getOtp());

            throw new OtpException("Invalid OTP");
        }

        otp.setVerified(true);
        repository.save(otp);

        log.info("OTP verified successfully for {}", request.getIdentifier());

        return true;
    }

    // =========================================================
    // 🔹 FACTORY WRAPPER METHOD
    // =========================================================
    private void sendViaFactory(OtpSendContext request, String otpValue) {

        OtpSendContext context = OtpSendContext.builder()
                .channel(request.getChannel())
                .email(request.getEmail())
                .phoneNumber(request.getPhoneNumber())
                .otp(otpValue)
                .otpPurpose(request.getOtpPurpose())
                .build();

        log.info("Dispatching OTP via factory | channel={}", request.getChannel());

        factory.getSender(request.getChannel()).send(context);
    }
}