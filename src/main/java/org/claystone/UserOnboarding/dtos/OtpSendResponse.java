package org.claystone.UserOnboarding.dtos;

package com.atu.merchant.onboarding.auth.dto;

public record OtpSendResponse(
        String otpRefId,
        String maskedMobile,
        int expiresInSeconds,
        int resendCooldownSeconds
) {}


//MAKE IT GETTER SETTER