package org.claystone.UserOnboarding.dtos;

package com.atu.merchant.onboarding.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record OtpVerifyRequest(
        @NotBlank(message = "otpRefId is required")
        String otpRefId,

        @NotBlank(message = "OTP is required")
        @Pattern(regexp = "^\\d{6}$", message = "OTP must be a 6-digit number")
        String otp
) {}