package com.happytails.portal.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record UpdateVolunteerProfileRequest(
    @NotBlank(message = "Full name is required")
    @Size(max = 150)
    String fullName,

    @Size(max = 30)
    String phone,

    @Size(max = 100)
    String city,

    Double latitude,

    Double longitude,

    Boolean availableForRescue,

    Set<String> skills
) {
}
