package com.happytails.portal.dto.request;

import com.happytails.portal.entity.enums.UrgencyLevel;
import jakarta.validation.constraints.NotBlank;

public record RescueCaseRequest(
        @NotBlank(message = "Animal type is required")
        String animalType,

        @NotBlank(message = "Description is required")
        String description,

        @NotBlank(message = "Location address is required")
        String locationAddress,

        @NotBlank(message = "City is required")
        String city,

        Double latitude,
        Double longitude,

        @NotBlank(message = "Contact name is required")
        String contactName,

        @NotBlank(message = "Contact phone is required")
        String contactPhone,

        UrgencyLevel urgency,
        String imageUrl
) {
}
