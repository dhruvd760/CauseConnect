package com.happytails.portal.dto.opportunity;

import com.happytails.portal.dto.ngo.NgoSummaryDto;
import com.happytails.portal.entity.enums.OpportunityCategory;
import com.happytails.portal.entity.enums.OpportunityStatus;
import com.happytails.portal.entity.enums.UrgencyLevel;

import java.time.LocalDateTime;

public record OpportunityResponse(
    Long id,
    NgoSummaryDto ngo,
    String title,
    String description,
    OpportunityCategory category,
    UrgencyLevel urgency,
    String locationAddress,
    String city,
    Double latitude,
    Double longitude,
    LocalDateTime startDateTime,
    LocalDateTime endDateTime,
    LocalDateTime applicationDeadline,
    Integer maxVolunteers,
    long acceptedVolunteersCount,
    long remainingSpots,
    Double creditedHours,
    OpportunityStatus status,
    String bannerImageUrl,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
}
