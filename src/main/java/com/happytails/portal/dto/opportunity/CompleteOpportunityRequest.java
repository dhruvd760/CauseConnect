package com.happytails.portal.dto.opportunity;

import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.util.Map;

public record CompleteOpportunityRequest(
    @PositiveOrZero(message = "Custom credited hours must be zero or positive")
    Double customCreditedHours,

    Map<Long, Double> volunteerHoursOverrides,

    @Size(max = 2000)
    String completionNotes
) {
}
