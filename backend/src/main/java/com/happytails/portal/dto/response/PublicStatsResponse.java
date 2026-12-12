package com.happytails.portal.dto.response;

public record PublicStatsResponse(
        long totalVolunteers,
        long verifiedNgosCount,
        long completedInitiativesCount,
        double totalHoursServed
) {
}
