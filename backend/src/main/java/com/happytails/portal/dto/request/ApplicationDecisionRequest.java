package com.happytails.portal.dto.request;

import com.happytails.portal.entity.enums.ApplicationStatus;
import jakarta.validation.constraints.NotNull;

public record ApplicationDecisionRequest(
        @NotNull(message = "Decision is required")
        ApplicationStatus decision,
        String notes
) {
}
