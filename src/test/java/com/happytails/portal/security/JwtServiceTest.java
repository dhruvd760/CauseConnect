package com.happytails.portal.security;

import com.happytails.portal.config.JwtProperties;
import com.happytails.portal.entity.User;
import com.happytails.portal.entity.enums.UserRole;
import com.happytails.portal.exception.InvalidTokenException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    private JwtService jwtService;
    private User user;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(new JwtProperties(
            "TestOnlyHappyTailsAllianceSuperSecretJWTKey2026!",
            3600000L,
            86400000L
        ));
        user = User.builder()
            .id(42L)
            .fullName("Priya Nair")
            .email("priya@example.com")
            .role(UserRole.VOLUNTEER)
            .build();
    }

    @Test
    void generateAndValidateAccessToken_extractsUserClaims() {
        String token = jwtService.generateAccessToken(user);

        assertThat(jwtService.isAccessTokenValid(token)).isTrue();
        assertThat(jwtService.extractEmail(token)).isEqualTo("priya@example.com");
        assertThat(jwtService.extractUserId(token)).isEqualTo(42L);
        assertThat(jwtService.extractRole(token)).isEqualTo("ROLE_VOLUNTEER");
    }

    @Test
    void refreshToken_isRejectedWhenValidatedAsAccessToken() {
        String refreshToken = jwtService.generateRefreshToken(user);

        assertThat(jwtService.isAccessTokenValid(refreshToken)).isFalse();
        assertThatThrownBy(() -> jwtService.parseAndValidateToken(refreshToken, JwtService.TOKEN_TYPE_ACCESS))
            .isInstanceOf(InvalidTokenException.class);
    }

    @Test
    void malformedToken_throwsInvalidTokenException() {
        assertThat(jwtService.isAccessTokenValid("not.a.jwt")).isFalse();
        assertThatThrownBy(() -> jwtService.parseAndValidateToken("not.a.jwt", JwtService.TOKEN_TYPE_ACCESS))
            .isInstanceOf(InvalidTokenException.class);
    }
}
