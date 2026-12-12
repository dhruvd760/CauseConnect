package com.happytails.portal.dto.opportunity;

import com.happytails.portal.dto.ngo.NgoSummaryDto;
import com.happytails.portal.entity.enums.OpportunityCategory;

import java.time.LocalDateTime;

public record CompletedInitiativeResponse(
    Long id,
    String title,
    String description,
    OpportunityCategory category,
    String city,
    LocalDateTime startDateTime,
    LocalDateTime endDateTime,
    Double creditedHours,
    String bannerImageUrl,
    NgoSummaryDto ngo,
    long volunteerCount,
    double totalHoursLogged,
    String impactSummary
) {
}
