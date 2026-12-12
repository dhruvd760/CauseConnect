package com.happytails.portal.dto.response;

import com.happytails.portal.entity.Opportunity;
import com.happytails.portal.entity.enums.OpportunityCategory;
import com.happytails.portal.entity.enums.OpportunityStatus;
import com.happytails.portal.entity.enums.UrgencyLevel;

import java.time.LocalDateTime;

public record OpportunityResponse(
        Long id,
        Long ngoId,
        String ngoName,
        String ngoCity,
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
        Double creditedHours,
        OpportunityStatus status,
        String bannerImageUrl,
        String requirements,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static OpportunityResponse from(Opportunity opp, long acceptedCount) {
        return new OpportunityResponse(
                opp.getId(),
                opp.getNgo().getId(),
                opp.getNgo().getOrganizationName(),
                opp.getNgo().getCity(),
                opp.getTitle(),
                opp.getDescription(),
                opp.getCategory(),
                opp.getUrgency(),
                opp.getLocationAddress(),
                opp.getCity(),
                opp.getLatitude(),
                opp.getLongitude(),
                opp.getStartDateTime(),
                opp.getEndDateTime(),
                opp.getApplicationDeadline(),
                opp.getMaxVolunteers(),
                acceptedCount,
                opp.getCreditedHours(),
                opp.getStatus(),
                opp.getBannerImageUrl(),
                opp.getRequirements(),
                opp.getCreatedAt(),
                opp.getUpdatedAt()
        );
    }
}
