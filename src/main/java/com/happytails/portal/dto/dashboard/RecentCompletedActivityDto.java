package com.happytails.portal.dto.dashboard;

import com.happytails.portal.entity.enums.OpportunityCategory;

import java.time.LocalDateTime;

public record RecentCompletedActivityDto(
    Long participationId,
    Long opportunityId,
    String opportunityTitle,
    OpportunityCategory category,
    Long ngoId,
    String ngoName,
    LocalDateTime completedAt,
    Double hoursLogged,
    String ngoFeedback
) {
}
