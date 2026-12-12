package com.happytails.portal.security;

import com.happytails.portal.config.JwtProperties;
import com.happytails.portal.entity.User;
import com.happytails.portal.exception.InvalidTokenException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Date;

@Service
public class JwtService {

    public static final String TOKEN_TYPE_ACCESS = "ACCESS";
    public static final String TOKEN_TYPE_REFRESH = "REFRESH";

    private final JwtProperties jwtProperties;
    private final SecretKey signingKey;

    public JwtService(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;
        this.signingKey = buildSigningKey(jwtProperties.secret());
    }

    public String generateAccessToken(User user) {
        return buildToken(user, TOKEN_TYPE_ACCESS, jwtProperties.expirationMs());
    }

    public String generateRefreshToken(User user) {
        return buildToken(user, TOKEN_TYPE_REFRESH, jwtProperties.refreshExpirationMs());
    }

    public Claims parseAndValidateToken(String token, String expectedType) {
        try {
            Claims claims = Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();

            String tokenType = claims.get("tokenType", String.class);
            if (!expectedType.equals(tokenType)) {
                throw new InvalidTokenException("Invalid token type.");
            }
            return claims;
        } catch (JwtException | IllegalArgumentException ex) {
            throw new InvalidTokenException("Invalid or expired JWT token.");
        }
    }

    public boolean isAccessTokenValid(String token) {
        try {
            parseAndValidateToken(token, TOKEN_TYPE_ACCESS);
            return true;
        } catch (InvalidTokenException ex) {
            return false;
        }
    }

    public String extractEmail(String token) {
        return parseAndValidateToken(token, TOKEN_TYPE_ACCESS).getSubject();
    }

    public Long extractUserId(String token) {
        Number userId = parseAndValidateToken(token, TOKEN_TYPE_ACCESS).get("userId", Number.class);
        return userId != null ? userId.longValue() : null;
    }

    public String extractRole(String token) {
        return parseAndValidateToken(token, TOKEN_TYPE_ACCESS).get("role", String.class);
    }

    public long getAccessExpirationSeconds() {
        return jwtProperties.expirationMs() / 1000L;
    }

    private String buildToken(User user, String tokenType, long ttlMs) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + ttlMs);

        return Jwts.builder()
            .subject(user.getEmail())
            .claim("userId", user.getId())
            .claim("email", user.getEmail())
            .claim("role", user.getRole().asAuthority())
            .claim("tokenType", tokenType)
            .issuedAt(now)
            .expiration(expiry)
            .signWith(signingKey)
            .compact();
    }

    private SecretKey buildSigningKey(String rawSecret) {
        byte[] keyBytes;
        try {
            byte[] decoded = Decoders.BASE64.decode(rawSecret);
            keyBytes = decoded.length >= 32 ? decoded : rawSecret.getBytes(StandardCharsets.UTF_8);
        } catch (IllegalArgumentException ex) {
            keyBytes = rawSecret.getBytes(StandardCharsets.UTF_8);
        }

        if (keyBytes.length < 32) {
            try {
                keyBytes = MessageDigest.getInstance("SHA-256").digest(keyBytes);
            } catch (NoSuchAlgorithmException e) {
                throw new IllegalStateException("SHA-256 algorithm unavailable", e);
            }
        }
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
