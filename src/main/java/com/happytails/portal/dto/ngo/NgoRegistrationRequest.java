package com.happytails.portal.dto.ngo;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NgoRegistrationRequest(
    @NotBlank(message = "Admin full name is required")
    @Size(max = 150)
    String adminFullName,

    @NotBlank(message = "Admin email is required")
    @Email(message = "Admin email must be valid")
    String adminEmail,

    @NotBlank(message = "Admin password is required")
    @Size(min = 8, max = 100, message = "Admin password must be between 8 and 100 characters")
    String adminPassword,

    @Size(max = 30)
    String adminPhone,

    @NotBlank(message = "Organization name is required")
    @Size(max = 200)
    String organizationName,

    @NotBlank(message = "Registration number is required")
    @Size(max = 100)
    String registrationNumber,

    @Size(max = 1000)
    String missionStatement,

    @Size(max = 4000)
    String description,

    @NotBlank(message = "Contact email is required")
    @Email(message = "Contact email must be valid")
    String contactEmail,

    @Size(max = 30)
    String contactPhone,

    @Size(max = 500)
    String websiteUrl,

    @Size(max = 500)
    String logoUrl,

    @Size(max = 500)
    String address,

    @NotBlank(message = "City is required")
    @Size(max = 100)
    String city,

    Double latitude,

    Double longitude
) {
}
