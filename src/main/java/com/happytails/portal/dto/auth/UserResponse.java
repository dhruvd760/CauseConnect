package com.happytails.portal.dto.auth;

import com.happytails.portal.entity.enums.AuthProvider;
import com.happytails.portal.entity.enums.UserRole;

import java.time.LocalDateTime;
import java.util.Set;

public record UserResponse(
    Long id,
    String fullName,
    String email,
    String phone,
    AuthProvider provider,
    UserRole role,
    Set<String> skills,
    String city,
    Double latitude,
    Double longitude,
    boolean availableForRescue,
    LocalDateTime createdAt
) {
}
