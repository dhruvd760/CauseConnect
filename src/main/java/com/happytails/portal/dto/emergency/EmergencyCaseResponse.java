package com.happytails.portal.dto.emergency;

import com.happytails.portal.entity.enums.EmergencyStatus;
import com.happytails.portal.entity.enums.UrgencyLevel;

import java.time.LocalDateTime;

public record EmergencyCaseResponse(
    Long id,
    String reporterName,
    String reporterPhone,
    String reporterEmail,
    Long reportedByUserId,
    String animalType,
    String title,
    String description,
    String locationAddress,
    String city,
    Double latitude,
    Double longitude,
    UrgencyLevel urgency,
    EmergencyStatus status,
    String photoUrl,
    Long assignedNgoId,
    String assignedNgoName,
    Long linkedOpportunityId,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
}
