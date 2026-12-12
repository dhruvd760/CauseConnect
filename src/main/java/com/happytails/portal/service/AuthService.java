package com.happytails.portal.service;

import com.happytails.portal.dto.auth.AuthResponse;
import com.happytails.portal.dto.auth.LoginRequest;
import com.happytails.portal.dto.auth.RefreshTokenRequest;
import com.happytails.portal.dto.auth.RegisterRequest;
import com.happytails.portal.dto.auth.UpdateVolunteerProfileRequest;
import com.happytails.portal.dto.auth.UserResponse;
import com.happytails.portal.entity.User;
import com.happytails.portal.entity.enums.AuthProvider;
import com.happytails.portal.entity.enums.UserRole;
import com.happytails.portal.exception.BusinessRuleException;
import com.happytails.portal.exception.DuplicateResourceException;
import com.happytails.portal.exception.ResourceNotFoundException;
import com.happytails.portal.repository.UserRepository;
import com.happytails.portal.security.JwtService;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final DtoMapper dtoMapper;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new DuplicateResourceException("An account with email " + request.email() + " already exists.");
        }

        UserRole requestedRole = request.role() != null ? request.role() : UserRole.VOLUNTEER;
        if (requestedRole == UserRole.NGO_ADMIN) {
            throw new BusinessRuleException(
                "NGO administrators must register through /api/v1/ngos/register."
            );
        }

        User user = User.builder()
            .fullName(request.fullName().trim())
            .email(request.email().trim().toLowerCase())
            .passwordHash(passwordEncoder.encode(request.password()))
            .phone(request.phone())
            .provider(AuthProvider.LOCAL)
            .role(requestedRole)
            .skills(request.skills() != null ? new LinkedHashSet<>(request.skills()) : new LinkedHashSet<>())
            .city(request.city())
            .latitude(request.latitude())
            .longitude(request.longitude())
            .availableForRescue(Boolean.TRUE.equals(request.availableForRescue()))
            .build();

        User saved = userRepository.save(user);
        return buildAuthResponse(saved);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.email().trim().toLowerCase(), request.password())
        );

        User user = userRepository.findByEmailIgnoreCase(request.email().trim())
            .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        // Ensure skills collection is initialized inside transaction
        user.getSkills().size();
        return buildAuthResponse(user);
    }

    @Transactional(readOnly = true)
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        Claims claims = jwtService.parseAndValidateToken(request.refreshToken(), JwtService.TOKEN_TYPE_REFRESH);
        String email = claims.getSubject();

        User user = userRepository.findByEmailIgnoreCase(email)
            .orElseThrow(() -> new ResourceNotFoundException("User not found for refresh token."));

        user.getSkills().size();
        return buildAuthResponse(user);
    }

    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(Long userId) {
        User user = userRepository.findWithSkillsById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        return dtoMapper.toUserResponse(user);
    }

    @Transactional
    public UserResponse updateProfile(Long userId, UpdateVolunteerProfileRequest request) {
        User user = userRepository.findWithSkillsById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        user.setFullName(request.fullName().trim());
        user.setPhone(request.phone());
        user.setCity(request.city());
        user.setLatitude(request.latitude());
        user.setLongitude(request.longitude());
        if (request.availableForRescue() != null) {
            user.setAvailableForRescue(request.availableForRescue());
        }
        if (request.skills() != null) {
            user.setSkills(new LinkedHashSet<>(request.skills()));
        }

        User updated = userRepository.save(user);
        return dtoMapper.toUserResponse(updated);
    }

    private AuthResponse buildAuthResponse(User user) {
        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);
        return new AuthResponse(
            accessToken,
            refreshToken,
            "Bearer",
            jwtService.getAccessExpirationSeconds(),
            dtoMapper.toUserResponse(user)
        );
    }
}
