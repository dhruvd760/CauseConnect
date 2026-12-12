package com.happytails.portal.dto.response;

import com.happytails.portal.entity.Opportunity;
import com.happytails.portal.entity.enums.OpportunityCategory;

import java.time.LocalDateTime;

public record CompletedOpportunityResponse(
        Long id,
        String title,
        String description,
        OpportunityCategory category,
        String city,
        LocalDateTime startDateTime,
        LocalDateTime endDateTime,
        Double creditedHours,
        String bannerImageUrl,
        Long ngoId,
        String ngoName,
        String ngoLogoUrl,
        long volunteerCount,
        String impactSummary
) {
    public static CompletedOpportunityResponse from(Opportunity opp, long volunteerCount) {
        double totalHours = volunteerCount * (opp.getCreditedHours() != null ? opp.getCreditedHours() : 0.0);
        String summary = String.format("%d volunteer(s) served %.1f total hours for %s.",
                volunteerCount, totalHours, opp.getNgo().getOrganizationName());
        return new CompletedOpportunityResponse(
                opp.getId(),
                opp.getTitle(),
                opp.getDescription(),
                opp.getCategory(),
                opp.getCity(),
                opp.getStartDateTime(),
                opp.getEndDateTime(),
                opp.getCreditedHours(),
                opp.getBannerImageUrl(),
                opp.getNgo().getId(),
                opp.getNgo().getOrganizationName(),
                opp.getNgo().getLogoUrl(),
                volunteerCount,
                summary
        );
    }
}
