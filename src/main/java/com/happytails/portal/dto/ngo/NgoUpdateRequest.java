package com.happytails.portal.dto.ngo;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NgoUpdateRequest(
    @NotBlank(message = "Organization name is required")
    @Size(max = 200)
    String organizationName,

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
