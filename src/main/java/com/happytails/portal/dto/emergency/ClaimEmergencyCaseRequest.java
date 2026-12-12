package com.happytails.portal.dto.emergency;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;

public record ClaimEmergencyCaseRequest(
    boolean createRescueOpportunity,
    LocalDateTime startDateTime,
    LocalDateTime endDateTime,
    @Min(1) Integer maxVolunteers,
    @Positive Double creditedHours
) {
}
