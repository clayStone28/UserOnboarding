package org.claystone.UserOnboarding.service;

import org.claystone.UserOnboarding.dtos.*;
import org.claystone.UserOnboarding.entities.OtpVerification;
import org.claystone.UserOnboarding.entities.UserAccount;
import org.claystone.UserOnboarding.repositories.OtpVerificationRepository;
import org.claystone.UserOnboarding.repositories.UserAccountRepository;
import org.claystone.UserOnboarding.common.enums.OnboardingStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class OtpAuthService {

    private final OtpVerificationRepository otpRepository;
    private final UserAccountRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider; // Component that signs JWTs

    private static final int OTP_EXPIRY_SECONDS = 180;
    private static final int RESEND_COOLDOWN_SECONDS = 30;
    private static final int MAX_VERIFY_ATTEMPTS = 3;

    @Transactional
    public OtpSendResponse sendOtp(OtpSendRequest request) {
        // Generate cryptographically strong 6-digit OTP
        String rawOtp = String.format("%06d", new SecureRandom().nextInt(1_000_000));
        String otpRefId = "OTP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        OtpVerification verification = OtpVerification.builder()
                .otpRefId(otpRefId)
                .mobile(request.mobile())
                .userType(request.userType())
                .otpHash(passwordEncoder.encode(rawOtp))
                .attemptCount(0)
                .verified(false)
                .expiresAt(Instant.now().plus(OTP_EXPIRY_SECONDS, ChronoUnit.SECONDS))
                .build();

        otpRepository.save(verification);

        // Replace with SMS gateway integration (e.g., MSG91 / Twilio / AWS SNS)
        log.info("Dispatching OTP [{}] to mobile [{}] (ref={})", rawOtp, request.mobile(), otpRefId);

        String masked = request.mobile().replaceAll("(?<=\\d{4})\\d(?=\\d{2})", "*");
        return new OtpSendResponse(otpRefId, masked, OTP_EXPIRY_SECONDS, RESEND_COOLDOWN_SECONDS);
    }

    @Transactional
    public AuthTokenResponse verifyOtp(OtpVerifyRequest request) {
        OtpVerification record = otpRepository.findByOtpRefId(request.otpRefId())
                .orElseThrow(() -> new IllegalArgumentException("Invalid OTP reference ID"));

        if (record.isVerified()) {
            throw new IllegalStateException("OTP has already been used");
        }
        if (Instant.now().isAfter(record.getExpiresAt())) {
            throw new IllegalStateException("OTP has expired. Please request a new one.");
        }
        if (record.getAttemptCount() >= MAX_VERIFY_ATTEMPTS) {
            throw new IllegalStateException("Maximum verification attempts exceeded. Request a new OTP.");
        }

        if (!passwordEncoder.matches(request.otp(), record.getOtpHash())) {
            record.setAttemptCount(record.getAttemptCount() + 1);
            otpRepository.save(record);
            throw new IllegalArgumentException("Invalid 6-digit OTP");
        }

        record.setVerified(true);
        otpRepository.save(record);

        // Fetch existing user (for resume flow) or create a new user account
        UserAccount user = userRepository.findByMobile(record.getMobile())
                .orElseGet(() -> userRepository.save(
                        UserAccount.builder()
                                .userId("USR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                                .mobile(record.getMobile())
                                .userType(record.getUserType())
                                .onboardingStatus(OnboardingStatus.OTP_VERIFIED)
                                .build()
                ));

        String token = jwtTokenProvider.generateToken(user.getUserId(), user.getMobile(), user.getUserType());
        String nextStep = resolveNextOnboardingStep(user);

        return new AuthTokenResponse(
                user.getUserId(),
                user.getMobile(),
                user.getUserType(),
                user.getOnboardingStatus().name(),
                nextStep,
                token
        );
    }

    private String resolveNextOnboardingStep(UserAccount user) {
        if ("SUB_USER".equals(user.getUserType())) {
            return "MERCHANT_DASHBOARD";
        }
        return switch (user.getOnboardingStatus()) {
            case OTP_VERIFIED -> "BUSINESS_KYC";
            case KYC_PENDING, KYC_REUPLOAD_REQUIRED -> "KYC_STATUS_SCREEN";
            case KYC_APPROVED -> "SETTLEMENT_BANK_SETUP";
            case BANK_VERIFIED -> "DEVICE_PAIRING_OR_ACTIVATE";
            case ACTIVE -> "MERCHANT_DASHBOARD";
        };
    }
}