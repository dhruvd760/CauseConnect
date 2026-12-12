package com.happytails.portal.controller;

import com.happytails.portal.dto.request.ForgotPasswordRequest;
import com.happytails.portal.dto.request.LoginRequest;
import com.happytails.portal.dto.request.RefreshTokenRequest;
import com.happytails.portal.dto.request.RegisterRequest;
import com.happytails.portal.dto.request.UpdateProfileRequest;
import com.happytails.portal.dto.response.AuthResponse;
import com.happytails.portal.dto.response.SecurityQuestionResponse;
import com.happytails.portal.dto.response.UserResponse;
import com.happytails.portal.security.UserPrincipal;
import com.happytails.portal.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Registration, login, JWT refresh, logout, and current user profile")
public class AuthController {

    private final AuthService authService;

    @Value("${spring.security.oauth2.client.registration.google.client-id:not-configured}")
    private String googleClientId;

    @PostMapping("/register")
    @Operation(summary = "Register a volunteer or citizen account", description = "Protected by Google reCAPTCHA v3 when enabled.")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping("/login")
    @Operation(summary = "Login with email and password", description = "Returns JWT access token and refresh token. Protected by reCAPTCHA v3 when enabled.")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Refresh access token", description = "Rotates the refresh token and issues a new access token.")
    public ResponseEntity<AuthResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return ResponseEntity.ok(authService.refresh(request));
    }

    @PostMapping("/logout")
    @Operation(summary = "Logout and revoke refresh token")
    public ResponseEntity<Void> logout(@RequestBody(required = false) RefreshTokenRequest request) {
        authService.logout(request);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    @Operation(summary = "Get current authenticated user profile")
    public ResponseEntity<UserResponse> me(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(authService.getCurrentUser(principal.getEmail()));
    }

    @PutMapping("/me")
    @Operation(summary = "Update current authenticated user profile")
    public ResponseEntity<UserResponse> updateMe(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody UpdateProfileRequest request
    ) {
        return ResponseEntity.ok(authService.updateProfile(principal.getEmail(), request));
    }

    @GetMapping("/oauth2/status")
    @Operation(summary = "Check whether Google OAuth2 client credentials are configured")
    public ResponseEntity<Map<String, Boolean>> oauth2Status() {
        boolean configured = googleClientId != null
                && !googleClientId.isBlank()
                && !"not-configured".equals(googleClientId);
        return ResponseEntity.ok(Map.of("googleEnabled", configured));
    }

    @GetMapping("/forgot-password/question")
    @Operation(summary = "Get security question for password reset")
    public ResponseEntity<SecurityQuestionResponse> getSecurityQuestion(@RequestParam String email) {
        return ResponseEntity.ok(authService.getSecurityQuestion(email));
    }

    @PostMapping("/forgot-password/reset")
    @Operation(summary = "Reset password using security question answer")
    public ResponseEntity<Map<String, String>> resetPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        authService.resetPasswordWithSecurityQuestion(request);
        return ResponseEntity.ok(Map.of("message", "Password reset successfully."));
    }
}
