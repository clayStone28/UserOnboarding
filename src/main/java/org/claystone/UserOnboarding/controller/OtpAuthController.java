package org.claystone.UserOnboarding.controller;

import org.claystone.UserOnboarding.dtos.AuthTokenResponse;
import org.claystone.UserOnboarding.dtos.OtpSendRequest;
import org.claystone.UserOnboarding.dtos.OtpSendResponse;
import org.claystone.UserOnboarding.dtos.OtpVerifyRequest;
import org.claystone.UserOnboarding.service.OtpAuthService;
import org.claystone.UserOnboarding.dtos.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/onboarding/otp")
@RequiredArgsConstructor
public class OtpAuthController {
    @Autowired
    private final OtpAuthService otpAuthService;

    /**
     * Step 1A: Generates and dispatches a 6-digit OTP to the Merchant or Sub-User.
     */
    @PostMapping("/send")
    public ResponseEntity<ApiResponse<OtpSendResponse>> sendOtp(
            @Valid @RequestBody OtpSendRequest request) {

        OtpSendResponse response = otpAuthService.sendOtp(request);
        return ResponseEntity.ok(ApiResponse.success("OTP sent successfully", response));
    }

    /**
     * Step 1B: Verifies the OTP, provisions or fetches the user account,
     * issues a JWT access token, and returns the next userOnboarding step.
     */
    @PostMapping("/verify")
    public ResponseEntity<ApiResponse<AuthTokenResponse>> verifyOtp(
            @Valid @RequestBody OtpVerifyRequest request) {

        AuthTokenResponse response = otpAuthService.verifyOtp(request);
        return ResponseEntity.ok(ApiResponse.success("Account verified successfully", response));
    }
}