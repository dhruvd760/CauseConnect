package com.happytails.portal.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NgoRegisterRequest(
        @NotBlank(message = "Admin full name is required")
        @Size(max = 120)
        String adminFullName,

        @NotBlank(message = "Admin email is required")
        @Email(message = "Invalid admin email format")
        String adminEmail,

        @NotBlank(message = "Password is required")
        @Size(min = 8, max = 100)
        String password,

        String adminPhone,

        @NotBlank(message = "Organization name is required")
        @Size(max = 180)
        String organizationName,

        @NotBlank(message = "Registration number is required")
        @Size(max = 100)
        String registrationNumber,

        @Size(max = 500)
        String missionStatement,

        String description,

        @NotBlank(message = "Contact email is required")
        @Email(message = "Invalid contact email format")
        String contactEmail,

        String contactPhone,
        String websiteUrl,
        String logoUrl,
        String address,
        String city,
        Double latitude,
        Double longitude,
        String securityQuestion,
        String securityAnswer
) {
}
