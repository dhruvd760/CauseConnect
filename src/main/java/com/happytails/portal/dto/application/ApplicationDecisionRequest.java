package com.happytails.portal.dto.application;

import com.happytails.portal.entity.enums.ApplicationStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ApplicationDecisionRequest(
    @NotNull(message = "Decision is required")
    ApplicationStatus decision,

    @Size(max = 2000, message = "Notes must not exceed 2000 characters")
    String notes
) {
}
