package com.happytails.portal.dto.request;

import jakarta.validation.constraints.Min;

public record CompleteOpportunityRequest(
        @Min(value = 0, message = "Verified hours must be non-negative")
        Double verifiedHours,
        String feedback
) {
}
