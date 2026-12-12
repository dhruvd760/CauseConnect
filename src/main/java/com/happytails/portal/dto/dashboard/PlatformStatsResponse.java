package com.happytails.portal.dto.dashboard;

public record PlatformStatsResponse(
    long totalVolunteers,
    long verifiedNgosCount,
    long completedInitiativesCount,
    double totalHoursServed
) {
}
