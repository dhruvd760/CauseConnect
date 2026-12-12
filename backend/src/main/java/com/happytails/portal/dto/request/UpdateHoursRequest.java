package com.happytails.portal.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record UpdateHoursRequest(
        @NotNull(message = "Hours is required")
        @Min(value = 0, message = "Hours cannot be negative")
        Double hours,
        String feedback
) {
}
