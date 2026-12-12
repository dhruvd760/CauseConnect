package com.happytails.portal.dto.request;

import com.happytails.portal.entity.enums.RescueCaseStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateCaseStatusRequest(
        @NotNull(message = "Status is required")
        RescueCaseStatus status,
        Long assignedNgoId
) {
}
