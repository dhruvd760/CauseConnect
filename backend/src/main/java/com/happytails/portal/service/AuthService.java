package com.happytails.portal.service;

import com.happytails.portal.dto.request.ForgotPasswordRequest;
import com.happytails.portal.dto.request.LoginRequest;
import com.happytails.portal.dto.request.RefreshTokenRequest;
import com.happytails.portal.dto.request.RegisterRequest;
import com.happytails.portal.dto.request.UpdateProfileRequest;
import com.happytails.portal.dto.response.AuthResponse;
import com.happytails.portal.dto.response.SecurityQuestionResponse;
import com.happytails.portal.dto.response.UserResponse;
import com.happytails.portal.entity.RefreshToken;
import com.happytails.portal.entity.User;
import com.happytails.portal.entity.enums.AuthProvider;
import com.happytails.portal.entity.enums.Role;
import com.happytails.portal.exception.InvalidCredentialsException;
import com.happytails.portal.exception.InvalidOperationException;
import com.happytails.portal.exception.ResourceNotFoundException;
import com.happytails.portal.repository.RefreshTokenRepository;
import com.happytails.portal.repository.UserRepository;
import com.happytails.portal.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Value("${app.auth.allow-admin-registration:false}")
    private boolean allowAdminRegistration;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new DataIntegrityViolationException("Email is already registered: " + normalizedEmail);
        }

        Role assignedRole = request.role() != null ? request.role() : Role.VOLUNTEER;
        if (assignedRole == Role.NGO_ADMIN) {
            throw new InvalidOperationException("Cannot self-register with role NGO_ADMIN. Use NGO registration for NGO accounts.");
        }
        if (assignedRole == Role.ADMIN && !allowAdminRegistration) {
            throw new InvalidOperationException("Admin self-registration is disabled in this environment.");
        }

        User user = User.builder()
                .fullName(request.fullName().trim())
                .email(normalizedEmail)
                .passwordHash(passwordEncoder.encode(request.password()))
                .securityQuestion(request.securityQuestion() != null && !request.securityQuestion().isBlank()
                        ? request.securityQuestion().trim() : null)
                .securityAnswerHash(request.securityAnswer() != null && !request.securityAnswer().isBlank()
                        ? passwordEncoder.encode(request.securityAnswer().trim().toLowerCase()) : null)
                .phone(request.phone())
                .provider(AuthProvider.LOCAL)
                .role(assignedRole)
                .skills(request.skills())
                .city(request.city())
                .latitude(request.latitude())
                .longitude(request.longitude())
                .availableForRescue(Boolean.TRUE.equals(request.availableForRescue()))
                .build();

        user = userRepository.save(user);
        return issueTokens(user);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(normalizedEmail, request.password())
        );

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password."));

        return issueTokens(user);
    }

    @Transactional
    public AuthResponse refresh(RefreshTokenRequest request) {
        String tokenHash = jwtService.hashToken(request.refreshToken());
        RefreshToken existingToken = refreshTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new InvalidCredentialsException("Invalid refresh token."));

        if (Boolean.TRUE.equals(existingToken.getRevoked())) {
            throw new InvalidCredentialsException("Refresh token has been revoked.");
        }
        if (existingToken.getExpiryDate().isBefore(Instant.now())) {
            existingToken.setRevoked(true);
            refreshTokenRepository.save(existingToken);
            throw new InvalidCredentialsException("Refresh token has expired.");
        }

        // Rotate: revoke old token and issue new pair
        existingToken.setRevoked(true);
        refreshTokenRepository.save(existingToken);

        return issueTokens(existingToken.getUser());
    }

    @Transactional
    public void logout(RefreshTokenRequest request) {
        if (request != null && request.refreshToken() != null && !request.refreshToken().isBlank()) {
            String tokenHash = jwtService.hashToken(request.refreshToken());
            refreshTokenRepository.findByTokenHash(tokenHash).ifPresent(token -> {
                token.setRevoked(true);
                refreshTokenRepository.save(token);
            });
        }
    }

    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(String email) {
        User user = userRepository.findByEmail(email.toLowerCase())
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        return UserResponse.from(user);
    }

    @Transactional
    public UserResponse updateProfile(String email, UpdateProfileRequest request) {
        User user = userRepository.findByEmail(email.toLowerCase())
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        user.setFullName(request.fullName().trim());
        user.setPhone(request.phone());
        user.setCity(request.city());
        user.setSkills(request.skills());
        if (request.availableForRescue() != null) {
            user.setAvailableForRescue(request.availableForRescue());
        }
        return UserResponse.from(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public SecurityQuestionResponse getSecurityQuestion(String email) {
        String normalizedEmail = email.trim().toLowerCase();
        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new ResourceNotFoundException("No account found with email: " + normalizedEmail));
        if (user.getSecurityQuestion() == null || user.getSecurityQuestion().isBlank()
                || user.getSecurityAnswerHash() == null) {
            throw new InvalidOperationException("No security question is configured for this account.");
        }
        return new SecurityQuestionResponse(user.getEmail(), user.getSecurityQuestion());
    }

    @Transactional
    public void resetPasswordWithSecurityQuestion(ForgotPasswordRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new ResourceNotFoundException("No account found with email: " + normalizedEmail));
        if (user.getSecurityAnswerHash() == null) {
            throw new InvalidOperationException("No security question is configured for this account.");
        }
        String normalizedAnswer = request.securityAnswer().trim().toLowerCase();
        if (!passwordEncoder.matches(normalizedAnswer, user.getSecurityAnswerHash())) {
            throw new InvalidCredentialsException("Incorrect security answer.");
        }
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
        refreshTokenRepository.revokeAllByUser(user);
    }

    public AuthResponse issueTokens(User user) {
        String accessToken = jwtService.generateAccessToken(user);
        String rawRefreshToken = jwtService.generateRawRefreshToken();
        String refreshTokenHash = jwtService.hashToken(rawRefreshToken);

        RefreshToken refreshToken = RefreshToken.builder()
                .user(user)
                .tokenHash(refreshTokenHash)
                .expiryDate(Instant.now().plusMillis(jwtService.getRefreshTokenExpirationMs()))
                .revoked(false)
                .build();
        refreshTokenRepository.save(refreshToken);

        return AuthResponse.of(
                accessToken,
                rawRefreshToken,
                jwtService.getAccessTokenExpirationMs(),
                UserResponse.from(user)
        );
    }
}
