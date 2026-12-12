package com.happytails.portal.dto.ngo;

import com.happytails.portal.dto.auth.UserResponse;

public record NgoAuthResponse(
    String accessToken,
    String refreshToken,
    String tokenType,
    long expiresInSeconds,
    UserResponse adminUser,
    NgoProfileResponse ngoProfile
) {
}
