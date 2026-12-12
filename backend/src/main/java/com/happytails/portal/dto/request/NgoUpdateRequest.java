package com.happytails.portal.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NgoUpdateRequest(
        @NotBlank(message = "Organization name is required")
        @Size(max = 180)
        String organizationName,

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
        Double longitude
) {
}
