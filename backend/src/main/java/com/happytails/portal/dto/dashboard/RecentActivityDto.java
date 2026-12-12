package com.happytails.portal.dto.dashboard;

import com.happytails.portal.entity.enums.OpportunityCategory;

import java.time.LocalDateTime;

public record RecentActivityDto(
        Long opportunityId,
        String opportunityTitle,
        String ngoName,
        LocalDateTime completedAt,
        double hoursContributed,
        String ngoFeedback,
        OpportunityCategory category
) {
}
