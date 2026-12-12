package com.happytails.portal.dto.response;

import com.happytails.portal.entity.User;
import com.happytails.portal.entity.enums.AuthProvider;
import com.happytails.portal.entity.enums.Role;

import java.time.LocalDateTime;

public record UserResponse(
        Long id,
        String fullName,
        String email,
        String phone,
        AuthProvider provider,
        Role role,
        String skills,
        String city,
        Double latitude,
        Double longitude,
        Boolean availableForRescue,
        Boolean active,
        LocalDateTime createdAt
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.getProvider(),
                user.getRole(),
                user.getSkills(),
                user.getCity(),
                user.getLatitude(),
                user.getLongitude(),
                user.getAvailableForRescue(),
                user.getActive(),
                user.getCreatedAt()
        );
    }
}
