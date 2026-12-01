package org.claystone.UserOnboarding.dtos;

public record AuthTokenResponse(
        String userId,
        String mobile,
        String userType,
        String onboardingStatus,
        String nextStep,
        String accessToken
) {}