package com.happytails.portal.dto.auth;

import com.happytails.portal.entity.enums.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record RegisterRequest(
    @NotBlank(message = "Full name is required")
    @Size(max = 150, message = "Full name must not exceed 150 characters")
    String fullName,

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    String email,

    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 100, message = "Password must be between 8 and 100 characters")
    String password,

    @Size(max = 30, message = "Phone must not exceed 30 characters")
    String phone,

    UserRole role,

    Set<String> skills,

    @Size(max = 100)
    String city,

    Double latitude,

    Double longitude,

    Boolean availableForRescue
) {
}
