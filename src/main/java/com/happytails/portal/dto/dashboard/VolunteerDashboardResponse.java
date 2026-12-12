package com.happytails.portal.dto.dashboard;

import com.happytails.portal.entity.enums.ImpactTier;
import com.happytails.portal.entity.enums.OpportunityCategory;

import java.util.List;
import java.util.Map;

public record VolunteerDashboardResponse(
    double totalHoursContributed,
    long completedActivitiesCount,
    long upcomingActivitiesCount,
    long pendingApplicationsCount,
    ImpactTier impactTier,
    Map<OpportunityCategory, Double> hoursByCategory,
    List<MonthlyHoursDto> monthlyHoursTrend,
    List<RecentCompletedActivityDto> recentCompletedActivities
) {
}
