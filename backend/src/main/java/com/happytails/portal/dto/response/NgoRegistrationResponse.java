package com.happytails.portal.dto.response;

public record NgoRegistrationResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresInMs,
        UserResponse user,
        NgoProfileResponse ngo
) {
    public static NgoRegistrationResponse of(AuthResponse auth, NgoProfileResponse ngo) {
        return new NgoRegistrationResponse(
                auth.accessToken(),
                auth.refreshToken(),
                auth.tokenType(),
                auth.expiresInMs(),
                auth.user(),
                ngo
        );
    }
}
