package com.happytails.portal.dto.emergency;

import com.happytails.portal.entity.enums.UrgencyLevel;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateEmergencyCaseRequest(
    @NotBlank(message = "Reporter name is required")
    @Size(max = 150)
    String reporterName,

    @NotBlank(message = "Reporter phone is required")
    @Size(max = 30)
    String reporterPhone,

    @Email(message = "Reporter email must be valid")
    String reporterEmail,

    @NotBlank(message = "Animal type is required")
    @Size(max = 80)
    String animalType,

    @NotBlank(message = "Case title is required")
    @Size(max = 200)
    String title,

    @NotBlank(message = "Case description is required")
    @Size(max = 3000)
    String description,

    @NotBlank(message = "Location address is required")
    @Size(max = 500)
    String locationAddress,

    @NotBlank(message = "City is required")
    @Size(max = 100)
    String city,

    Double latitude,

    Double longitude,

    UrgencyLevel urgency,

    @Size(max = 500)
    String photoUrl
) {
}
